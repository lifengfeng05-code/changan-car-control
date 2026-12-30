package com.changancar.control

import android.content.Intent

import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.util.Log

import android.view.View
import android.view.animation.Animation
import android.view.animation.RotateAnimation
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.changancar.control.api.ApiCode
import com.changancar.control.api.ApiException
import com.changancar.control.api.CarApiClient
import com.changancar.control.api.CommandChannel
import com.changancar.control.api.ControlCommands
import com.changancar.control.api.EnvConfig
import com.changancar.control.ble.BleManager
import com.changancar.control.ble.BleManager.Companion.State as BleState
import com.changancar.control.databinding.ActivityMainBinding
import com.changancar.control.model.*
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var currentCarStatus: CarStatus? = null
    private var isEngineRunning = false
    private var vehicleList: List<VehicleInfo> = emptyList()
    private var currentTempSetting = 18



    // 背景设置：记录当前正在设置哪个页面的背景（"main" / "login"）
    private var pendingBgTarget: String? = null

    // 蓝牙控车
    private lateinit var bleManager: BleManager
    private var isBluetoothControl = false
    /** 当前账号对当前车是否具备 car_control 权限（共享车默认没有） */
    private var carControlDenied = false
    /** 车辆 TUID（唤醒 T-BOX 用，从 /app2/api/car/data 里取） */
    private var carTuid = ""
    /** 上次车况快照距今分钟数，用于判断是否需要唤醒 */
    private var snapshotAgeMin = 0

    // 缓存的控车验证码（官方APP缓存后静默发送，对用户无感）
    private var cachedPinVerifyCode: String = ""

    companion object {
        private const val REQ_PICK_BG = 2001
        private const val PREFS_CTRL = "car_control_prefs"
        private const val KEY_PIN_VERIFY_CODE = "pin_verify_code"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window.navigationBarColor = resources.getColor(R.color.ui_screen_bottom, null)
        androidx.core.view.WindowCompat.getInsetsController(window, binding.root).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        if (!CarControlApplication.getInstance().isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        loadBackground()

        // 加载缓存的控车验证码
        cachedPinVerifyCode = getSharedPreferences(PREFS_CTRL, MODE_PRIVATE)
            .getString(KEY_PIN_VERIFY_CODE, "") ?: ""

        // Debug: save raw API responses to app cache
        CarApiClient.debugDir = cacheDir

        // 初始化蓝牙管理器（任何蓝牙异常都不能影响主界面启动）
        bleManager = BleManager(application)
        val bleReady = try {
            bleManager.init()
        } catch (e: Throwable) {
            Log.w("MainActivity", "蓝牙初始化失败，降级为纯云端: ${e.message}")
            false
        }
        Log.i("MainActivity", "BLE ready=$bleReady")

        CrashReporter.showIfAny(this)
        initViews()
        setupClickListeners()
        loadVehicleList()
    }

    private fun initViews() {
        binding.tvFuelValue.text = "--"
        binding.tvOilMileageValue.text = "--"
        binding.tvTotalMileageValue.text = "--"
        updateControlModeUI()
    }

    // ================================================================
    // 点击事件绑定
    // ================================================================

    private fun setupClickListeners() {
        // 快捷控车按钮
        binding.btnLock.setOnClickListener { doControl("闭锁", ControlCommand.LOCK) }
        binding.btnUnlock.setOnClickListener { doControl("解锁", ControlCommand.UNLOCK) }
        binding.btnEngineStart.setOnClickListener { doControl("启动", ControlCommand.ENGINE) }
        binding.btnEngineStop.setOnClickListener { doControl("熄火", ControlCommand.ENGINE) }
        binding.btnFindCar.setOnClickListener { doControl("寻车", ControlCommand.HORN) }
        binding.btnWindowGap.setOnClickListener { doControl("车窗缝", ControlCommand.WINDOW_DOWN) }
        binding.btnCloseWindow.setOnClickListener { doControl("关闭车窗", ControlCommand.WINDOW_UP) }
        binding.btnLightShowOn.setOnClickListener { doControl("灯光秀开", ControlCommand.LIGHT_SHOW_ON) }
        binding.btnLightShowOff.setOnClickListener { doControl("灯光秀关", ControlCommand.LIGHT_SHOW_OFF) }
        // 「自定义」位改为入口：用车数据（位置/报告/车检/保养）
        binding.btnCustom.setOnClickListener {
            startActivity(Intent(this, MoreActivity::class.java))
        }

        // 空调温度调节
        binding.btnTempUp.setOnClickListener { adjustTemp(1) }
        binding.btnTempDown.setOnClickListener { adjustTemp(-1) }
        binding.ivAcPower.setOnClickListener { Toast.makeText(this, "空调功能开发中", Toast.LENGTH_SHORT).show() }
        binding.btnSummerMode.setOnClickListener { Toast.makeText(this, "夏季模式功能开发中", Toast.LENGTH_SHORT).show() }
        binding.btnWinterMode.setOnClickListener { Toast.makeText(this, "冬季模式功能开发中", Toast.LENGTH_SHORT).show() }

        // 车辆状态卡片 → 车况详情页
        binding.cardVehicleStatus.setOnClickListener {
            startActivity(Intent(this, CarStatusActivity::class.java))
        }

        // 车辆位置卡片 → 车辆位置地图页
        binding.cardVehicleLocation.setOnClickListener {
            val status = currentCarStatus
            if (status != null && status.latitude != 0.0 && status.longitude != 0.0) {
                val intent = Intent(this, CarLocationActivity::class.java).apply {
                    putExtra("latitude", status.latitude)
                    putExtra("longitude", status.longitude)
                }
                startActivity(intent)
            } else {
                Toast.makeText(this, "位置信息暂不可用", Toast.LENGTH_SHORT).show()
            }
        }

        // 远程拍照卡片 → 远程拍照页
        binding.cardRemoteCamera.setOnClickListener {
            startActivity(Intent(this, CarCameraActivity::class.java))
        }

        // 设置菜单
        binding.ivToolbarSettings.setOnClickListener { showSettingsMenu() }

        // 控车模式切换：网络控制 / 蓝牙控制
        setupControlModeToggle()

        // 刷新按钮
        binding.ivToolbarRefresh.setOnClickListener {
            val anim = RotateAnimation(
                0f, 360f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
            ).apply {
                duration = 600
                repeatCount = Animation.INFINITE
            }
            binding.ivToolbarRefresh.startAnimation(anim)
            loadCarStatus()
            // 数据返回后停止动画（loadCarStatus 是协程异步，用一个短延时兜底）
            binding.root.postDelayed({
                binding.ivToolbarRefresh.clearAnimation()
            }, 3000)
        }
    }

    // ================================================================
    // 控车模式切换：网络控制 / 蓝牙控制
    // ================================================================

    private fun setupControlModeToggle() {
        binding.tvControlNetwork.setOnClickListener {
            if (isBluetoothControl) {
                isBluetoothControl = false
                updateControlModeUI()
                // 断开 BLE
                bleManager.disconnect()
            }
        }
        binding.tvControlBluetooth.setOnClickListener {
            if (!isBluetoothControl) {
                isBluetoothControl = true
                updateControlModeUI()
                // 启动 BLE 扫描
                startBleScanAndConnect()
            }
        }
    }

    private fun updateControlModeUI() {
        val activeBackground = resources.getDrawable(R.drawable.bg_tab_active, theme)
        val inactiveBackground = resources.getDrawable(R.drawable.bg_tab_inactive, theme)
        val inactiveColor = resources.getColor(R.color.ui_text_secondary, theme)
        val activeTint = android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
        val inactiveTint = android.content.res.ColorStateList.valueOf(inactiveColor)

        val networkActive = !isBluetoothControl
        binding.tvControlNetwork.background = if (networkActive) activeBackground else inactiveBackground
        binding.tvControlBluetooth.background = if (networkActive) inactiveBackground else activeBackground
        binding.tvControlNetwork.setTextColor(if (networkActive) android.graphics.Color.WHITE else inactiveColor)
        binding.tvControlBluetooth.setTextColor(if (networkActive) inactiveColor else android.graphics.Color.WHITE)
        binding.tvControlNetwork.compoundDrawableTintList = if (networkActive) activeTint else inactiveTint
        binding.tvControlBluetooth.compoundDrawableTintList = if (networkActive) inactiveTint else activeTint
        binding.tvControlNetwork.setTypeface(null, if (networkActive) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)
        binding.tvControlBluetooth.setTypeface(null, if (networkActive) android.graphics.Typeface.NORMAL else android.graphics.Typeface.BOLD)
    }

    private fun startBleScanAndConnect() {
        // 检查蓝牙钥匙是否已下载
        if (!bleManager.isKeyReady()) {
            AlertDialog.Builder(this)
                .setTitle("蓝牙钥匙")
                .setMessage("蓝牙钥匙尚未下载。请在引力域APP中进入「我的爱车」下载蓝牙钥匙后再试。\n\n（或通过Frida Hook抓取钥匙下载API端点后再集成）")
                .setPositiveButton("检查钥匙状态") { _, _ -> checkAndUpdateKeyStatus() }
                .setNeutralButton("输入认证码") { _, _ -> showAuthCodeDialog() }
                .setNegativeButton("我知道了", null)
                .show()
            return
        }

        lifecycleScope.launch {
            showToast("正在扫描车辆蓝牙...")
            bleManager.startScan { device ->
                lifecycleScope.launch {
                    val name = device.name ?: "Unknown"
                    showToast("发现设备: $name")
                    bleManager.stopScan()
                    bleManager.connect(device.address, bleManager.getKeyId())
                }
            }
        }
    }

    // ================================================================
    // 车辆列表加载
    // ================================================================

    private fun loadVehicleList() {
        val user = CarControlApplication.getInstance().currentUser ?: return
        lifecycleScope.launch {
            try {
                val result = CarApiClient.getVehicleList(user.token)
                if (result.isSuccess) {
                    vehicleList = result.getOrNull() ?: emptyList()
                    if (vehicleList.isNotEmpty()) {
                        val v = vehicleList.first()
                        user.selectedCarId = v.carId
                        user.selectedVin = v.vin
                        CarControlApplication.getInstance().saveUserInfo(user)
                    }
                    loadCarStatus()
                } else {
                    val ex = result.exceptionOrNull()
                    if (ex?.message == "TOKEN_EXPIRED") handleTokenExpired()
                    else loadCarStatus()
                }
            } catch (e: Exception) {
                loadCarStatus()
            }
        }
    }

    // ================================================================
    // 车辆状态加载
    // ================================================================

    private fun loadCarStatus() {
        val user = CarControlApplication.getInstance().currentUser ?: return
        val carId = user.selectedCarId.ifEmpty { return }
        checkControlPermission(user.token, carId)

        lifecycleScope.launch {
            try {
                val result = CarApiClient.getCarStatusRaw(user.token, carId)
                if (result.isSuccess) {
                    val (status, raw) = result.getOrThrow()
                    carTuid = raw.optString("tuid").ifBlank { carTuid }
                    snapshotAgeMin = carDataAgeMinutes(status.lastUpdateTime) ?: 0
                    updateUI(status)
                } else {
                    val ex = result.exceptionOrNull()
                    if (ex?.message == "TOKEN_EXPIRED") handleTokenExpired()
                }
            } catch (_: Exception) { /* silent */ }
        }
    }

    /** 车况快照距今多少分钟；解析失败返回 null（字段形如 "2026-10-31 08:16:04"） */
    private fun carDataAgeMinutes(ts: String): Int? {
        if (ts.length < 16) return null
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val d = fmt.parse(if (ts.length == 16) "$ts:00" else ts.take(19)) ?: return null
            ((System.currentTimeMillis() - d.time) / 60000L).toInt()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 风控拦截（1004）时：先发控车校验短信，再输入短信码换授权，然后重发指令。
     * 依据第三方 HA 集成的真车结论：/app2/api/code/cac/sms + /app2/api/control/auth。
     */
    private fun showControlSmsDialog(
        actionName: String,
        command: ControlCommand,
        user: UserInfo,
        carId: String,
        pin: String
    ) {
        val input = EditText(this)
        input.hint = "短信校验码"
        input.inputType = InputType.TYPE_CLASS_NUMBER

        val builder = AlertDialog.Builder(this)
            .setTitle("需要短信校验")
            .setMessage("云端要求账户安全校验（code 1004）。点「发送短信」后输入收到的校验码，一次授权可用很久。")
            .setView(input)
            .setPositiveButton("发送短信", null)
            .setNegativeButton("取消", null)

        val dialog = builder.create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                lifecycleScope.launch {
                    val mobile = user.phone
                    val r = CarApiClient.sendControlSms(mobile)
                    val txt = r.getOrNull() ?: ("发送失败：" + (r.exceptionOrNull()?.message ?: ""))
                    dialog.setMessage("云端要求账户安全校验（code 1004）。\n$txt\n收到短信后填入下面并点「确认授权」。")
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).text = "确认授权"
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val code = input.text.toString().trim()
                        if (code.isEmpty()) return@setOnClickListener
                        lifecycleScope.launch {
                            val a = CarApiClient.controlAuth(carId, code)
                            if (a.isFailure) {
                                showToast("授权失败：" + (a.exceptionOrNull()?.message ?: ""))
                                return@launch
                            }
                            dialog.dismiss()
                            showToast("授权成功，正在重试")
                            launchControl(actionName, command, user, carId, pin)
                        }
                    }
                }
            }
        }
        dialog.show()
    }

    /** 控车被云端拒绝时的诊断弹窗（可一键复制，拿去和官方抓包比对） */
    private fun showControlDebugDialog(actionName: String, msg: String) {
        val info = CarApiClient.lastControlDebug.ifBlank { "(无记录)" }
        AlertDialog.Builder(this)
            .setTitle("${actionName}未成功")
            .setMessage(
                msg + "\n\n" +
                        "诊断信息：\n$info\n\n" +
                        "说明：HTTP 通道 /app2/api/control/execute 与 V2 通道对本车均返回失败；" +
                        "官方 App 真机走的是原生加密通道（/api/car/secretControl），需要抓包才能复刻。"
            )
            .setPositiveButton("复制诊断") { _, _ ->
                val cm = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                cm.setPrimaryClip(android.content.ClipData.newPlainText("ctl", msg + "\n" + info))
                showToast("已复制")
            }
            .setNegativeButton("关闭", null)
            .show()
    }

    /** 控车按钮的激活态：主色底、白色标签，图标置于白色圆形底上。 */
    private fun highlightControlButton(btn: android.view.View, active: Boolean) {
        val primary = resources.getColor(R.color.ui_primary, theme)
        val primarySoft = resources.getColor(R.color.ui_primary_soft, theme)
        val textPrimary = resources.getColor(R.color.ui_text_primary, theme)

        btn.backgroundTintList = if (active)
            android.content.res.ColorStateList.valueOf(primary) else null
        val labelColor = if (active) android.graphics.Color.WHITE else textPrimary

        if (btn is android.view.ViewGroup) {
            for (i in 0 until btn.childCount) {
                when (val child = btn.getChildAt(i)) {
                    is android.widget.TextView -> child.setTextColor(labelColor)
                    is android.widget.ImageView -> {
                        child.imageTintList = android.content.res.ColorStateList.valueOf(primary)
                        child.backgroundTintList = android.content.res.ColorStateList.valueOf(
                            if (active) android.graphics.Color.WHITE else primarySoft
                        )
                    }
                }
            }
        }
    }

    /** 查权限包：没有 car_control 就在标题栏提示"仅查看"，并拦住控车入口 */
    private fun checkControlPermission(token: String, carId: String) {
        lifecycleScope.launch {
            val r = CarApiClient.getCarPerms(token, carId)
            val perms = r.getOrNull() ?: return@launch
            carControlDenied = !perms.canControl
            if (carControlDenied) {
                val extra = if (perms.sharedPermId.isNotBlank()) "共享车·仅查看" else "仅查看"
                binding.tvUpdateTime.text = "$extra · 当前账号仅可查看车况"
                binding.tvUpdateTime.setTextColor(resources.getColor(R.color.ui_danger, theme))
                Log.w("CarCtrl", "无控车权限，perms=${perms.codes}")
            }
        }
    }

    private fun updateUI(status: CarStatus) {
        currentCarStatus = status

        // 发动机运行中 → 「启动」按钮点亮（蓝底白字），熄火后恢复原样
        highlightControlButton(binding.btnEngineStart, status.engineOn)
        Log.d("CarCtrl", "engineOn=${status.engineOn} engineStatus=${status.engineStatus}")

        // 车辆信息卡片
        binding.tvFuelValue.text = status.fuelLeftover.ifEmpty { "--" }
        binding.tvOilMileageValue.text = if (status.oilMileage.isNotEmpty() && status.oilMileage != "0" && status.oilMileage != "0.0")
            status.oilMileage else "--"
        binding.tvTotalMileageValue.text = if (status.totalOdometer > 0)
            "%.1f".format(status.totalOdometer) else "--"

        // 车内温度
        currentTempSetting = if (status.temperature in 16..35) status.temperature else 25
        binding.tvTempLabel.text = "车内温度 ${status.temperature}°"
        binding.tvTempValue.text = "${currentTempSetting}°"

        // 胎压状态：任一胎压 < 2.0 bar → 异常黄色，全部 >= 2.0 → 正常绿色
        val tyreOk = status.isTyrePressureOk()
        binding.tvTyreStatus.text = if (tyreOk) "胎压正常" else "胎压异常"
        binding.tvTyreStatus.setTextColor(
            resources.getColor(if (tyreOk) R.color.ui_success else R.color.ui_warning, theme)
        )

        // 引擎状态
        isEngineRunning = status.engineOn

        // 位置信息
        if (status.latitude != 0.0 && status.longitude != 0.0) {
            binding.tvLocation.text = String.format("%.4f, %.4f", status.latitude, status.longitude)
        } else {
            binding.tvLocation.text = "位置信息暂无"
        }

        // 更新时间
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        // 用来判断车辆是否在线：车况快照时间（gpsTime）越旧，说明 T-BOX 离线，云端下发不了控车指令
        val fresh = status.lastUpdateTime
        val stale = carDataAgeMinutes(fresh)
        binding.tvUpdateTime.text = when {
            fresh.isBlank() -> "更新于 " + sdf.format(Date())
            stale != null && stale > 30 -> {
                val age = if (stale >= 60) "已离线 ${stale / 60} 小时" else "已离线 $stale 分钟"
                "车辆离线 · ${fresh.take(16)}\n$age"
            }
            stale != null && stale > 3 -> "车况 ${fresh.take(16)}\n$stale 分钟前"
            else -> "车况 ${fresh.take(16)}"
        }
        binding.tvUpdateTime.setTextColor(
            resources.getColor(
                if (stale != null && stale > 30) R.color.ui_danger else R.color.ui_text_secondary,
                theme
            )
        )
    }

    // ================================================================
    // 温度调节
    // ================================================================

    private fun adjustTemp(delta: Int) {
        currentTempSetting = (currentTempSetting + delta).coerceIn(16, 32)
        binding.tvTempValue.text = "${currentTempSetting}°"
        Toast.makeText(this, "温度设为 ${currentTempSetting}°（需空调控制API）", Toast.LENGTH_SHORT).show()
    }

    // ================================================================
    private fun doControl(actionName: String, command: ControlCommand) {
        // 指令表判定：这条指令云端是否支持（寻车/拍照/泊车只能走蓝牙或原生页）
        val spec = ControlCommands.resolve(command.cmdType)
        if (spec != null && spec.channel != CommandChannel.CLOUD) {
            Log.d("CarCtrl", "${command.cmdType} → ${spec.label} 走 ${spec.channel}")
            doBluetoothControl(actionName, command)
            return
        }
        if (isBluetoothControl) {
            doBluetoothControl(actionName, command)
            return
        }

        val user = CarControlApplication.getInstance().currentUser ?: run {
            showToast("请先登录")
            return
        }
        val carId = user.selectedCarId.ifEmpty { return }

        // 共享车没有 car_control 权限时，云端会把"越权"包装成"指令发送异常[4000]"，
        // 这里提前拦下，直接告诉用户真实原因。
        if (carControlDenied) {
            AlertDialog.Builder(this)
                .setTitle("没有控车权限")
                .setMessage(
                    "当前账号对这台车只有查看权限（可看车况/位置/诊断，不能控车）。\n\n" +
                            "解决办法：请车主在长安官方 App 里把这台车共享给你，并勾选「车辆控制」；" +
                            "或者用车主本人的手机号登录本 App。"
                )
                .setPositiveButton("知道了", null)
                .show()
            return
        }

        ensurePinThenControl(actionName, command, user, carId)
    }

    /**
     * 控车码前置：服务端 execute 强制要 pinVerifyCode（= 控车码），本地记住一次即可。
     * 若车端还没设过控车码（check-pin 回 code 5「请先设置控车码」），引导去官方 App 设置。
     */
    private fun ensurePinThenControl(
        actionName: String,
        command: ControlCommand,
        user: UserInfo,
        carId: String
    ) {
        val saved = CarApiClient.controlPin
        if (saved.isNotBlank()) {
            launchControl(actionName, command, user, carId, saved)
            return
        }
        val input = EditText(this)
        input.hint = "6 位控车码（官方 App 里设置的那个）"
        input.inputType = InputType.TYPE_CLASS_NUMBER
        input.filters = arrayOf(android.text.InputFilter.LengthFilter(6))

        AlertDialog.Builder(this)
            .setTitle("输入控车码")
            .setMessage("控车必须带控车码。若提示「请先设置控车码」，请先在长安官方 App 里设置一次；设置好后在这里填一次，之后会自动记住。")
            .setView(input)
            .setPositiveButton("确定并控车") { _, _ ->
                val pin = input.text.toString().trim()
                if (pin.length < 4) {
                    showToast("控车码长度不对")
                    return@setPositiveButton
                }
                CarApiClient.controlPin = pin
                launchControl(actionName, command, user, carId, pin)
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun launchControl(
        actionName: String,
        command: ControlCommand,
        user: UserInfo,
        carId: String,
        pin: String
    ) {
        lifecycleScope.launch {
            // 车况快照超过 10 分钟 → 车大概率在休眠，先走「极速唤醒」并等它上线
            if (snapshotAgeMin > 10 && carTuid.isNotBlank()) {
                showToast("车辆休眠，正在唤醒…")
                Log.d("CarCtrl", "wakeup tuid=$carTuid age=${snapshotAgeMin}min")
                CarApiClient.wakeUpTbox(user.token, carId, carTuid)
                for (i in 1..9) {
                    kotlinx.coroutines.delay(5000)
                    val fresh = CarApiClient.getCarStatusRaw(user.token, carId).getOrNull() ?: break
                    val age = carDataAgeMinutes(fresh.first.lastUpdateTime) ?: 0
                    snapshotAgeMin = age
                    Log.d("CarCtrl", "唤醒等待 #$i age=${age}min")
                    if (age <= 2) break
                }
                showToast("正在${actionName}...")
            }
        }
        lifecycleScope.launch {
            val r = try {
                CarApiClient.executeCommand(user.token, carId, command.cmdType, pin)
            } catch (e: Exception) {
                Result.failure(e)
            }
            val ex = r.exceptionOrNull()
            if (ex is com.changancar.control.api.ControlNeedSmsException) {
                showControlSmsDialog(actionName, command, user, carId, pin)
                return@launch
            }
            val msg = (ex?.message ?: r.getOrNull()?.message ?: "")
            // 控车码不对 / 未设置：清掉本地缓存，让用户重新输入或去官方 App 设置
            if (msg.contains("控车码") || msg.contains("pinVerifyCode") || msg.contains("密钥")) {
                CarApiClient.clearControlPin()
                Toast.makeText(this@MainActivity, msg + "（已清除本地控车码）", Toast.LENGTH_LONG).show()
                return@launch
            }
            // 云端拒绝下发（4000）时把请求/响应摊开，便于与官方 App 对照
            if (msg.contains("4000") || msg.contains("指令发送异常")) {
                showControlDebugDialog(actionName, msg)
                return@launch
            }
            handleExecResult(actionName, command, r)
        }
    }

    // ================================================================
    // 自定义菜单
    // ================================================================

    private fun showCustomMenu() {
        AlertDialog.Builder(this)
            .setTitle("自定义控车")
            .setItems(arrayOf("开后备箱", "开天窗", "关天窗", "刷新状态")) { _, which ->
                when (which) {
                    0 -> doControl("开后备箱", ControlCommand.TRUNK)
                    1 -> doControl("开天窗", ControlCommand.SUNROOF)
                    2 -> Toast.makeText(this, "关天窗功能开发中", Toast.LENGTH_SHORT).show()
                    3 -> loadCarStatus()
                }
            }.show()
    }

    private fun handleExecResult(actionName: String, command: ControlCommand, execResult: Result<ControlResult>) {
        if (execResult.isSuccess) {
            val ctrl = execResult.getOrNull()
            if (ctrl != null && ctrl.success) {
                Log.d("CarCtrl", "executeCommand SUCCESS: msg=${ctrl.message}")
                showToast("${actionName}指令已发送")
                if (command == ControlCommand.ENGINE) {
                    isEngineRunning = !isEngineRunning
                }
                binding.root.postDelayed({ loadCarStatus() }, 3000)
            } else {
                Log.e("CarCtrl", "executeCommand returned failure: msg=${ctrl?.message}")
                showToast("${actionName}失败: ${ctrl?.message ?: "未知错误"}")
            }
        } else {
            val errMsg = execResult.exceptionOrNull()?.message ?: "指令执行失败"
            Log.e("CarCtrl", "executeCommand FAILED: $errMsg")
            showToast("${actionName}失败: $errMsg")
        }
    }

    // ================================================================
    // ================================================================
    // 蓝牙控车
    // ================================================================

    private fun doBluetoothControl(actionName: String, command: ControlCommand) {
        // 检查蓝牙钥匙是否已下载
        if (!bleManager.isKeyReady()) {
            AlertDialog.Builder(this)
                .setTitle("蓝牙钥匙")
                .setMessage("蓝牙钥匙未就绪，是否检查钥匙下载状态？")
                .setPositiveButton("检查") { _, _ -> checkAndUpdateKeyStatus() }
                .setNeutralButton("输入认证码") { _, _ -> showAuthCodeDialog() }
                .setNegativeButton("取消", null)
                .show()
            return
        }

        when (bleManager.state.value) {
            BleState.READY -> {
                bleManager.sendControlCommand(command.cmdType) { success, message ->
                    runOnUiThread {
                        if (success) {
                            showToast("${actionName}指令已通过蓝牙发送")
                            binding.root.postDelayed({ loadCarStatus() }, 3000)
                        } else {
                            showToast("${actionName}失败: $message")
                        }
                    }
                }
            }
            BleState.SCANNING ->
                showToast("正在扫描蓝牙设备，请稍后...")
            BleState.IDLE, BleState.DISCONNECTED -> {
                showToast("蓝牙未连接，正在自动扫描...")
                startBleScanAndConnect()
            }
            else ->
                showToast("正在连接车辆蓝牙，请稍后...")
        }
    }

    /**
     * 检查并更新蓝牙钥匙状态
     * 调用 CarApiClient.checkKeyStatus(token, carId)
     */
    private fun checkAndUpdateKeyStatus() {
        val user = CarControlApplication.getInstance().currentUser ?: run {
            showToast("请先登录"); return
        }
        val carId = user.selectedCarId.ifEmpty {
            showToast("未选择车辆"); return
        }

        lifecycleScope.launch {
            showGlobalLoading(true)
            try {
                val result = CarApiClient.checkKeyStatus(user.token, user.phone, carId)
                showGlobalLoading(false)
                if (result.isSuccess) {
                    val hasKey = result.getOrNull() ?: false
                    if (hasKey) {
                        bleManager.setKeyInfo("downloaded", System.currentTimeMillis())
                        showToast("钥匙已就绪")
                    } else {
                        showToast("钥匙尚未下载")
                    }
                } else {
                    val err = result.exceptionOrNull()?.message ?: "未知错误"
                    showToast("检查失败: $err")
                }
            } catch (e: Exception) {
                showGlobalLoading(false)
                showToast("检查异常: ${e.message}")
            }
        }
    }

    /**
     * 弹出认证码输入对话框
     */
    private fun showAuthCodeDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 24)
        }
        val etCode = EditText(this).apply {
            hint = "请输入认证码"
            inputType = InputType.TYPE_CLASS_TEXT
        }
        layout.addView(etCode)

        AlertDialog.Builder(this)
            .setTitle("输入蓝牙钥匙认证码")
            .setMessage("请输入引力域APP收到的蓝牙钥匙激活认证码")
            .setView(layout)
            .setPositiveButton("激活") { _, _ ->
                val code = etCode.text.toString().trim()
                if (code.isNotEmpty()) activateWithAuthCode(code)
                else showToast("请输入认证码")
            }
            .setNegativeButton("取消", null)
            .show()
    }

    /**
     * 激活蓝牙钥匙（校验认证码）
     */
    private fun activateWithAuthCode(authCode: String) {
        val user = CarControlApplication.getInstance().currentUser ?: run {
            showToast("请先登录"); return
        }
        val phone = user.phone.ifEmpty {
            showToast("未获取到手机号"); return
        }

        lifecycleScope.launch {
            showGlobalLoading(true)
            showToast("正在激活蓝牙钥匙...")

            try {
                val result = CarApiClient.checkBluetoothAuthCode(user.token, phone, authCode)
                showGlobalLoading(false)

                if (result.isSuccess) {
                    val json = result.getOrThrow()
                    val code = json.optInt("code", -1)
                    if (code == 0) {
                        val data = json.optJSONObject("data")
                        val keyId = data?.optString("keyId")
                            ?: data?.optString("reqId")
                            ?: json.optString("keyId")
                            ?: "activated"
                        bleManager.setKeyInfo(keyId, System.currentTimeMillis())
                        showToast("蓝牙钥匙激活成功")

                        // 尝试从 CBD 通道拉取钥匙数据
                        val carId = user.selectedCarId.takeIf { it.isNotEmpty() }
                        val vin = user.selectedVin.takeIf { it.isNotEmpty() }
                        if (carId != null && vin != null) {
                            lifecycleScope.launch {
                                try {
                                    val cbdResult = CarApiClient.probeCbdChannels(user.token, carId, vin)
                                    if (cbdResult.isSuccess) {
                                        val cbdJson = cbdResult.getOrThrow()
                                        val cbdData = cbdJson.optJSONObject("data")
                                        val cbdKeyId = cbdData?.optString("keyId")
                                            ?: cbdJson.optString("keyId")
                                        val cbdKeyData = cbdData?.optString("keyData")
                                            ?: cbdData?.optString("bleKey")
                                        if (!cbdKeyId.isNullOrEmpty()) {
                                            bleManager.setKeyInfo(cbdKeyId, System.currentTimeMillis())
                                            android.util.Log.d("CarApi_BLE", "[CBD] merged keyId from cbd: $cbdKeyId")
                                        }
                                        if (!cbdKeyData.isNullOrEmpty()) {
                                            showToast("CBD通道获取到补充钥匙数据")
                                        }
                                        android.util.Log.d("CarApi_BLE", "[CBD] probe success: ${cbdJson.toString().take(500)}")
                                    } else {
                                        android.util.Log.w("CarApi_BLE", "[CBD] probe failed: ${cbdResult.exceptionOrNull()?.message}")
                                    }
                                } catch (e: Exception) {
                                    android.util.Log.w("CarApi_BLE", "[CBD] probe exception: ${e.message}")
                                }
                            }
                        }

                        // 激活成功后自动继续扫描连接
                        startBleScanAndConnect()
                    } else {
                        val msg = json.optString("message", json.optString("msg", "认证码校验失败"))
                        showToast("认证码校验失败: $msg")
                    }
                } else {
                    val err = result.exceptionOrNull()?.message ?: "未知错误"
                    showToast("认证码校验失败: $err")
                }
            } catch (e: Exception) {
                showGlobalLoading(false)
                showToast("激活异常: ${e.message}")
            }
        }
    }

    // ================================================================
    // UI 辅助
    // ================================================================

    private fun showGlobalLoading(show: Boolean) {
        binding.pbGlobal.visibility = if (show) View.VISIBLE else View.GONE
        val enabled = !show
        listOf(
            binding.btnLock, binding.btnUnlock, binding.btnEngineStart, binding.btnEngineStop,
            binding.btnFindCar, binding.btnWindowGap, binding.btnCloseWindow,
            binding.btnLightShowOn, binding.btnLightShowOff, binding.btnCustom
        ).forEach { it.isEnabled = enabled }
    }

    private fun handleTokenExpired() {
        showToast("登录已过期，请重新登录")
        CarControlApplication.getInstance().clearUserInfo()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    private fun showSettingsMenu() {
        val phone = CarControlApplication.getInstance().currentUser?.phone
            ?.ifEmpty { null }
        val phoneDisplay = "用户：" + (phone ?: "未知")
        val envDisplay = "网关：" + EnvConfig.currentEnv.label

        AlertDialog.Builder(this)
            .setTitle("设置")
            .setItems(
                arrayOf(phoneDisplay, envDisplay, "用车数据（位置/报告/车检/保养）", "接口自检", "个性化", "退出登录", "关于")
            ) { _, which ->
                when (which) {
                    0 -> { /* 手机号信息，不可点击 */ }
                    1 -> showEnvMenu()
                    2 -> startActivity(Intent(this, MoreActivity::class.java))
                    3 -> runSelfCheck()
                    4 -> showBackgroundMenu()
                    5 -> {
                        CarControlApplication.getInstance().clearUserInfo()
                        CarApiClient.clearSession()
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    }
                    6 -> AlertDialog.Builder(this)
                        .setTitle("关于")
                        .setMessage(
                            "长安汽车远程控车\n版本 1.1.0（协议修正版）\n\n" +
                                    "协议依据：官方 APK 混编层还原源码（axios/http.js）\n" +
                                    "接口清单：${com.changancar.control.api.ApiEndpoints.ALL.size} 条\n" +
                                    "云端指令：${ControlCommands.CLOUD_CMDS.size} 条\n" +
                                    "当前网关：${EnvConfig.baseUrl}"
                        )
                        .setPositiveButton("确定", null).show()
                }
            }.show()
    }

    /** 切换网关环境（开发/预生产/测试/腾讯云/正式） */
    private fun showEnvMenu() {
        val envs = com.changancar.control.api.ChanganEnv.entries.toTypedArray()
        val labels = envs.map { "${it.label}\n${it.baseUrl}" }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("选择网关环境")
            .setItems(labels) { _, which ->
                EnvConfig.select(this, envs[which])
                showToast("已切换到 ${envs[which].label}")
                loadVehicleList()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    /**
     * 接口自检：把链路逐段打一遍，失败点会直接显示出来（排障用，不影响业务流程）。
     *   1. token 刷新（顺带验证 refresh_token 是否有效）
     *   2. GET /app2/api/v3/user/cars-by-brand-codes
     *   3. POST /app2/api/car/data
     */
    private fun runSelfCheck() {
        val user = CarControlApplication.getInstance().currentUser ?: run {
            showToast("请先登录")
            return
        }
        val lines = StringBuilder()
        showToast("自检中…")
        lifecycleScope.launch {
            val t = CarApiClient.refreshAccessToken()
            lines.append("token 刷新: ").append(if (t.isBlank()) "失败（沿用旧 token）" else "OK")
            lines.append("\n环境: ").append(EnvConfig.baseUrl)

            val cars = CarApiClient.getVehicleList(user.token)
            lines.append("\n车辆列表: ")
                .append(cars.getOrNull()?.let { "${it.size} 台" } ?: "失败 ${cars.exceptionOrNull()?.message}")

            val carId = user.selectedCarId.ifEmpty { cars.getOrNull()?.firstOrNull()?.carId ?: "" }
            if (carId.isNotBlank()) {
                val st = CarApiClient.getCarStatusRaw(user.token, carId)
                lines.append("\n车况: ")
                    .append(st.getOrNull()?.let { "OK（字段 ${it.second.length()} 项）" }
                        ?: "失败 ${st.exceptionOrNull()?.message}")
                lines.append("\n车况原始: ").append(
                    st.getOrNull()?.second?.toString()?.take(600) ?: "-"
                )
            }
            AlertDialog.Builder(this@MainActivity)
                .setTitle("接口自检")
                .setMessage(lines.toString())
                .setPositiveButton("复制") { _, _ ->
                    val cm = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    cm.setPrimaryClip(android.content.ClipData.newPlainText("selfcheck", lines.toString()))
                    showToast("已复制")
                }
                .setNegativeButton("关闭", null)
                .show()
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun pickBackground(target: String) {
        pendingBgTarget = target
        startActivityForResult(BgHelper.pickIntent(), REQ_PICK_BG)
    }

    private fun showBackgroundMenu() {
        AlertDialog.Builder(this)
            .setTitle("选择背景")
            .setItems(arrayOf("主界面背景", "登录页背景", "取消")) { _, which ->
                when (which) {
                    0 -> pickBackground("main")
                    1 -> pickBackground("login")
                    2 -> { /* 取消 */ }
                }
            }.show()
    }

    private fun loadBackground() {
        val path = getSharedPreferences(BgHelper.PREFS_BG, MODE_PRIVATE).getString(BgHelper.KEY_BG_PATH_MAIN, null)
        BgHelper.applyMainBg(binding.root, path)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQ_PICK_BG || resultCode != RESULT_OK || data?.data == null) return
        val target = pendingBgTarget
        pendingBgTarget = null
        val ok = when (target) {
            "login" -> BgHelper.saveLoginBg(this, data.data!!, binding.root)
            else   -> BgHelper.saveMainBg(this, data.data!!, binding.root)
        }
        val label = when (target) { "login" -> "登录页" else -> "主界面" }
        showToast(if (ok) "${label}背景已更换" else "更换${label}背景失败")
    }

    override fun onResume() {
        super.onResume()
        if (CarControlApplication.getInstance().isLoggedIn()) loadCarStatus()
    }

    override fun onDestroy() {
        if (::bleManager.isInitialized) {
            bleManager.destroy()
        }
        super.onDestroy()
    }
}
