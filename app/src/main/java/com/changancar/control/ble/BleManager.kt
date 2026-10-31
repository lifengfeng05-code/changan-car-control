package com.changancar.control.ble

import android.Manifest
import android.annotation.SuppressLint
import android.app.Application
import android.bluetooth.*
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.ParcelUuid
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

/**
 * 蓝牙 BLE 管理器
 * 负责扫描车辆 TBox、建立 GATT 连接、发送控车指令
 *
 * 参考长安 APK 逆向分析：
 * - BlueKeyPlugin.connectBle(keyId, type) → 建立 BLE 连接
 * - BlueKeyPlugin.reqControlCar(command) → 发送控车指令
 * - BlueKeyPlugin2.sendBleCommand(cmd, id) → 新版发送命令
 */
@SuppressLint("MissingPermission")
class BleManager(private val app: Application) {

    companion object {
        private const val TAG = "BleManager"

        // 默认扫描超时（秒）
        private const val SCAN_TIMEOUT_SEC = 10L

        // 重连间隔（毫秒）
        private const val RECONNECT_DELAY_MS = 3000L

        // GATT 操作超时（毫秒）
        private const val GATT_TIMEOUT_MS = 5000L

        // === 客户端特征配置 UUID（标准） ===
        val CLIENT_CHARACTERISTIC_CONFIG =
            UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")

        // === 已知车辆 TBox BLE 名称前缀 ===
        val KNOWN_TBOX_PREFIXES = listOf(
            "CHANGAN", "Changan", "changan",
            "TBOX", "T-BOX", "tbox",
            "CCTBOX", "CC_TBOX",
            "CA_TBOX"
        )

        // BLE 状态枚举
        enum class State {
            IDLE,           // 空闲
            SCANNING,       // 扫描中
            CONNECTING,     // 连接中
            CONNECTED,      // 已连接
            DISCOVERING,    // 服务发现中
            READY,          // 就绪（可发送指令）
            DISCONNECTED    // 已断开
        }
    }

    // === 状态 ===
    private val _state = MutableStateFlow(State.IDLE)
    val state: StateFlow<State> = _state

    private val _connectedDevice = MutableStateFlow<BluetoothDevice?>(null)
    val connectedDevice: StateFlow<BluetoothDevice?> = _connectedDevice

    // === BLE 核心 ===
    private var bluetoothManager: BluetoothManager? = null
    private var bluetoothAdapter: BluetoothAdapter? = null
    private var bluetoothLeScanner: BluetoothLeScanner? = null
    private var bluetoothGatt: BluetoothGatt? = null

    // 发现的服务和特征
    private var discoveredServices: MutableMap<UUID, BluetoothGattService> = linkedMapOf()
    private var discoveredCharacteristics: MutableMap<UUID, BluetoothGattCharacteristic> = linkedMapOf()

    // === 蓝牙钥匙状态 ===
    private var bleKeyId: String? = null
    private var bleKeyExpiry: Long = 0
    private var isKeyReady: Boolean = false

    // === 协程 ===
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var scanJob: Job? = null
    private var connectJob: Job? = null

    // === 回调 ===
    private var onCommandResponse: ((Boolean, String) -> Unit)? = null

    // ================================================================
    // 初始化
    // ================================================================

    fun init(): Boolean {
        // 注意：Android 9/10 上 getSystemService(BLUETOOTH_SERVICE)/adapter 会因缺少
        // legacy 的 android.permission.BLUETOOTH 抛 SecurityException，必须兜住，
        // 否则 MainActivity.onCreate 直接崩（真机反馈过）。
        try {
            bluetoothManager = app.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            bluetoothAdapter = bluetoothManager?.adapter
            bluetoothLeScanner = bluetoothAdapter?.bluetoothLeScanner
        } catch (e: SecurityException) {
            Log.w(TAG, "蓝牙权限缺失，$TAG 降级为不可用: ${e.message}")
            bluetoothManager = null
            bluetoothAdapter = null
            bluetoothLeScanner = null
            return false
        } catch (e: Exception) {
            Log.w(TAG, "蓝牙初始化异常: ${e.message}")
            return false
        }

        if (bluetoothAdapter == null || !bluetoothAdapter!!.isEnabled) {
            Log.w(TAG, "Bluetooth not available or disabled")
            return false
        }

        // Android 12+ 权限预检
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(app, Manifest.permission.BLUETOOTH_CONNECT)
                != PackageManager.PERMISSION_GRANTED) {
                Log.w(TAG, "BLUETOOTH_CONNECT permission not granted")
                return false
            }
        }

        Log.i(TAG, "BleManager initialized")
        return true
    }

    // ================================================================
    // 蓝牙钥匙状态管理
    // ================================================================

    /** 设置钥匙信息（下载成功后调用） */
    fun setKeyInfo(keyId: String?, expiry: Long) {
        bleKeyId = keyId
        bleKeyExpiry = expiry
        isKeyReady = true
        Log.i(TAG, "Key info set: keyId=$keyId, expiry=$expiry")
    }

    /** 返回钥匙就绪状态 */
    fun isKeyReady(): Boolean = isKeyReady

    /** 返回当前钥匙ID */
    fun getKeyId(): String? = bleKeyId

    /** 清除钥匙信息 */
    fun clearKey() {
        bleKeyId = null
        bleKeyExpiry = 0
        isKeyReady = false
        Log.i(TAG, "Key info cleared")
    }

    // ================================================================
    // 扫描
    // ================================================================

    fun startScan(timeoutMs: Long = 10000, onDeviceFound: (BluetoothDevice) -> Unit = {}) {
        if (!isKeyReady) {
            Log.w(TAG, "Key not ready, cannot start scan")
            onCommandResponse?.invoke(false, "请先下载蓝牙钥匙")
            return
        }
        if (_state.value == State.SCANNING) return
        if (bluetoothLeScanner == null) {
            Log.e(TAG, "BLE scanner is null")
            return
        }

        _state.value = State.SCANNING
        discoveredServices.clear()
        discoveredCharacteristics.clear()
        Log.i(TAG, "Starting BLE scan...")

        val scanSettings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()

        val filters = KNOWN_TBOX_PREFIXES.map { prefix ->
            ScanFilter.Builder().setDeviceName(prefix).build()
        }.ifEmpty { null }

        scanJob = scope.launch {
            try {
                bluetoothLeScanner?.startScan(filters, scanSettings, object : ScanCallback() {
                    override fun onScanResult(callbackType: Int, result: ScanResult) {
                        val device = result.device
                        val name = device.name ?: "Unknown"
                        val rssi = result.rssi
                        Log.d(TAG, "Found: $name (${device.address}) RSSI=$rssi")
                        onDeviceFound(device)
                    }

                    override fun onScanFailed(errorCode: Int) {
                        Log.e(TAG, "Scan failed: errorCode=$errorCode")
                        _state.value = State.IDLE
                    }
                })

                delay(timeoutMs)
                stopScan()
            } catch (e: SecurityException) {
                Log.e(TAG, "Scan security exception: ${e.message}")
                _state.value = State.IDLE
            }
        }
    }

    fun stopScan() {
        scanJob?.cancel()
        try {
            bluetoothLeScanner?.stopScan(object : ScanCallback() {})
        } catch (_: Exception) {}
        if (_state.value == State.SCANNING) {
            _state.value = State.IDLE
        }
        Log.i(TAG, "Scan stopped")
    }

    // ================================================================
    // 连接
    // ================================================================

    fun connect(mac: String, keyId: String? = null, autoReconnect: Boolean = true) {
        if (!isKeyReady) {
            Log.w(TAG, "Key not ready, cannot connect")
            onCommandResponse?.invoke(false, "蓝牙钥匙未下载，请先下载钥匙")
            return
        }
        if (_state.value == State.CONNECTING || _state.value == State.CONNECTED) {
            Log.w(TAG, "Already connecting or connected")
            return
        }

        // 断开旧连接
        disconnect()

        // 通过 MAC 地址获取 BluetoothDevice
        val device: BluetoothDevice = try {
            bluetoothAdapter?.getRemoteDevice(mac) ?: run {
                Log.e(TAG, "Cannot get remote device for $mac")
                onCommandResponse?.invoke(false, "无法获取蓝牙设备: $mac")
                return
            }
        } catch (e: Exception) {
            Log.e(TAG, "getRemoteDevice exception: ${e.message}")
            onCommandResponse?.invoke(false, "获取蓝牙设备失败: ${e.message}")
            return
        }

        _state.value = State.CONNECTING
        _connectedDevice.value = device
        Log.i(TAG, "Connecting to ${device.name} (${device.address}) with keyId=${keyId ?: bleKeyId}...")

        try {
            bluetoothGatt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                device.connectGatt(app, autoReconnect, gattCallback,
                    BluetoothDevice.TRANSPORT_LE)
            } else {
                @Suppress("DEPRECATION")
                device.connectGatt(app, autoReconnect, gattCallback)
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Connect security exception: ${e.message}")
            _state.value = State.IDLE
        } catch (e: Exception) {
            Log.e(TAG, "Connect exception: ${e.message}")
            _state.value = State.IDLE
        }
    }

    fun disconnect() {
        try {
            bluetoothGatt?.disconnect()
            bluetoothGatt?.close()
        } catch (_: Exception) {}
        bluetoothGatt = null
        discoveredServices.clear()
        discoveredCharacteristics.clear()
        _state.value = State.DISCONNECTED
        _connectedDevice.value = null
        Log.i(TAG, "Disconnected")
    }

    // ================================================================
    // 发送控车指令
    // ================================================================

    /**
     * 通过 BLE 发送控车指令
     * @param command 控车指令字节数组（需对齐车辆 TBox 协议）
     * @param characteristicUuid 目标特征 UUID（默认第一个可写特征）
     * @param onResponse 响应回调 (success, message)
     */
    fun sendCommand(
        command: ByteArray,
        characteristicUuid: UUID? = null,
        onResponse: ((Boolean, String) -> Unit)? = null
    ) {
        if (_state.value != State.READY) {
            Log.w(TAG, "BLE not ready, state=${_state.value}")
            onResponse?.invoke(false, "蓝牙未就绪，当前状态: ${_state.value}")
            return
        }

        val gatt = bluetoothGatt ?: run {
            onResponse?.invoke(false, "GATT 未连接")
            return
        }

        // 确定目标特征
        val characteristic = if (characteristicUuid != null) {
            discoveredCharacteristics[characteristicUuid]
        } else {
            // 取第一个可写特征
            discoveredCharacteristics.values.firstOrNull {
                it.properties and BluetoothGattCharacteristic.PROPERTY_WRITE != 0
                    || it.properties and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE != 0
            }
        }

        if (characteristic == null) {
            Log.e(TAG, "No writable characteristic found")
            onResponse?.invoke(false, "未找到可写特征")
            return
        }

        this.onCommandResponse = onResponse

        try {
            characteristic.writeType = if (characteristic.properties and
                BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE != 0
            ) {
                BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
            } else {
                BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
            }
            characteristic.value = command

            val success = gatt.writeCharacteristic(characteristic)
            Log.d(TAG, "Write characteristic ${characteristic.uuid}: success=$success, data=${command.toHexString()}")

            if (!success) {
                onResponse?.invoke(false, "写入特征失败")
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Write security exception: ${e.message}")
            onResponse?.invoke(false, "权限错误: ${e.message}")
        }
    }

    /**
     * 发送控车指令（字符串版，用于高层调用）
     * 参考 APK 中的 reqControlCar(command) / sendBleCommand(cmd, id)
     */
    fun sendControlCommand(
        cmdType: String,
        onResponse: ((Boolean, String) -> Unit)? = null
    ) {
        // 构建控车指令字节数组
        // 协议格式（待验证）：
        // [0xAA, 0x55, cmdLen, cmdType_hi, cmdType_lo, ..., checksum]
        val cmdBytes = buildControlCommand(cmdType)
        sendCommand(cmdBytes, onResponse = onResponse)
    }

    /**
     * 构建控车指令字节数组
     * 默认协议格式：帧头 2B + 长度 1B + 指令类型 2B + 校验 1B
     */
    private fun buildControlCommand(cmdType: String): ByteArray {
        // 帧头: AA 55
        val frame = mutableListOf<Byte>(0xAA.toByte(), 0x55.toByte())

        // 指令类型: hex string → byte array
        val cmdBytes = cmdType.chunked(2).map { it.toInt(16).toByte() }
        frame.addAll(cmdBytes)

        // 长度: 帧头后
        frame.add(1, (frame.size - 2).toByte())

        // XOR 校验
        val checksum = frame.fold(0.toByte()) { acc, b -> (acc.toInt() xor b.toInt()).toByte() }
        frame.add(checksum)

        return frame.toByteArray()
    }

    // ================================================================
    // GATT 回调
    // ================================================================

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            Log.d(TAG, "onConnectionStateChange: status=$status newState=$newState")

            when (newState) {
                BluetoothProfile.STATE_CONNECTED -> {
                    _state.value = State.CONNECTED
                    Log.i(TAG, "GATT connected to ${gatt.device.address}")

                    // 延迟后发起服务发现
                    scope.launch {
                        delay(600) // 等待连接稳定
                        discoverServices(gatt)
                    }
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    Log.i(TAG, "GATT disconnected, status=$status")
                    _state.value = State.DISCONNECTED
                    bluetoothGatt = null
                }
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            Log.d(TAG, "onServicesDiscovered: status=$status")
            if (status == BluetoothGatt.GATT_SUCCESS) {
                discoveredServices.clear()
                discoveredCharacteristics.clear()

                for (service in gatt.services) {
                    discoveredServices[service.uuid] = service
                    Log.d(TAG, "Service: ${service.uuid} (type=${service.type})")

                    for (characteristic in service.characteristics) {
                        discoveredCharacteristics[characteristic.uuid] = characteristic
                        Log.d(TAG, "  Char: ${characteristic.uuid} props=0x${characteristic.properties.toString(16)}")

                        // 订阅通知
                        if (characteristic.properties and
                            BluetoothGattCharacteristic.PROPERTY_NOTIFY != 0
                        ) {
                            enableNotification(gatt, characteristic)
                        }
                    }
                }

                _state.value = State.READY
                Log.i(TAG, "Services discovered: ${discoveredServices.size} services, ${discoveredCharacteristics.size} characteristics")
            } else {
                Log.e(TAG, "Service discovery failed: status=$status")
                _state.value = State.CONNECTED
            }
        }

        override fun onCharacteristicWrite(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            status: Int
        ) {
            val success = status == BluetoothGatt.GATT_SUCCESS
            Log.d(TAG, "onCharacteristicWrite: ${characteristic.uuid} success=$success status=$status")

            onCommandResponse?.invoke(success,
                if (success) "指令已发送" else "写入失败(status=$status)")
        }

        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic
        ) {
            val data = characteristic.value
            Log.d(TAG, "onCharacteristicChanged: ${characteristic.uuid} data=${data?.toHexString()}")
            // 通知回调
            onCommandResponse?.invoke(true, "收到响应: ${data?.toHexString()}")
        }
    }

    // ================================================================
    // 内部辅助
    // ================================================================

    private fun discoverServices(gatt: BluetoothGatt) {
        _state.value = State.DISCOVERING
        try {
            val success = gatt.discoverServices()
            if (!success) {
                Log.e(TAG, "discoverServices returned false")
                scope.launch {
                    delay(1000)
                    if (_state.value == State.DISCOVERING) {
                        gatt.discoverServices()
                    }
                }
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "discoverServices security exception: ${e.message}")
            _state.value = State.CONNECTED
        }
    }

    private fun enableNotification(
        gatt: BluetoothGatt,
        characteristic: BluetoothGattCharacteristic
    ) {
        try {
            val descriptorUuid = CLIENT_CHARACTERISTIC_CONFIG
            val descriptor = characteristic.getDescriptor(descriptorUuid) ?: return

            gatt.setCharacteristicNotification(characteristic, true)
            descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
            gatt.writeDescriptor(descriptor)
            Log.d(TAG, "Notification enabled for ${characteristic.uuid}")
        } catch (e: SecurityException) {
            Log.w(TAG, "Enable notification security: ${e.message}")
        }
    }

    fun getDiscoveredServices(): Map<UUID, BluetoothGattService> = discoveredServices.toMap()
    fun getDiscoveredCharacteristics(): Map<UUID, BluetoothGattCharacteristic> = discoveredCharacteristics.toMap()

    fun isReady(): Boolean = _state.value == State.READY

    fun destroy() {
        disconnect()
        scope.cancel()
    }

    // Hex显示
    private fun ByteArray.toHexString(): String =
        joinToString(" ") { byte -> "%02X".format(byte) }
}
