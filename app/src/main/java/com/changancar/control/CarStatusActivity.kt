package com.changancar.control

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.changancar.control.api.CarApiClient
import com.changancar.control.model.CarStatus
import kotlinx.coroutines.launch
import org.json.JSONObject

class CarStatusActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_car_status)

        findViewById<View>(R.id.iv_back).setOnClickListener { finish() }
        findViewById<View>(R.id.iv_refresh).setOnClickListener { loadCarStatus() }

        loadCarStatus()
    }

    private fun loadCarStatus() {
        val user = CarControlApplication.getInstance().currentUser ?: run {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show()
            return
        }
        if (user.selectedCarId.isEmpty()) {
            // 未选择车辆 → 先加载车辆列表
            findViewById<View>(R.id.pb_loading)?.visibility = View.VISIBLE
            lifecycleScope.launch {
                try {
                    val result = CarApiClient.getVehicleList(user.token)
                    if (result.isSuccess) {
                        val list = result.getOrNull() ?: emptyList()
                        if (list.isNotEmpty()) {
                            val v = list.first()
                            user.selectedCarId = v.carId
                            user.selectedVin = v.vin
                            CarControlApplication.getInstance().saveUserInfo(user)
                            loadCarStatus()
                            return@launch
                        }
                    }
                } catch (_: Exception) {}
                findViewById<View>(R.id.pb_loading)?.visibility = View.GONE
                Toast.makeText(this@CarStatusActivity, "未选择车辆", Toast.LENGTH_SHORT).show()
            }
            return
        }
        val carId = user.selectedCarId

        findViewById<View>(R.id.pb_loading)?.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val result = CarApiClient.getCarStatusRaw(user.token, carId)
                if (result.isSuccess) {
                    val (carStatus, rawJson) = result.getOrThrow()
                    // Debug: 保存完整JSON到应用缓存目录
                    try {
                        val debugDir = java.io.File(cacheDir, "debug")
                        debugDir.mkdirs()
                        java.io.File(debugDir, "car_status_debug.json")
                            .writeText(rawJson.toString(2))
                        // 同时输出所有顶层key到日志，方便定位字段名
                        val keys = rawJson.keys().asSequence().toList()
                        android.util.Log.d("CarStatus", "=== All top-level keys: $keys ===")
                        // 搜索所有包含tire/tyre/pressure的深层key
                        val tireKeys = mutableListOf<String>()
                        collectAllTireKeys(rawJson, "", tireKeys)
                        android.util.Log.d("CarStatus", "=== Tire-related keys: $tireKeys ===")
                    } catch (e: Exception) {
                        android.util.Log.e("CarStatus", "Debug save failed: ${e.message}")
                    }
                    updateUI(carStatus, rawJson)
                } else {
                    val ex = result.exceptionOrNull()
                    val msg = if (ex?.message == "TOKEN_EXPIRED") "登录已过期"
                        else "加载失败: ${ex?.message ?: "未知错误"}"
                    Toast.makeText(this@CarStatusActivity, msg, Toast.LENGTH_SHORT).show()
                    Log.e("CarStatus", "getCarStatusRaw failed: ${ex?.message}", ex)
                }
            } catch (e: Exception) {
                Toast.makeText(this@CarStatusActivity, "加载失败: ${e.message ?: "未知错误"}", Toast.LENGTH_SHORT).show()
                Log.e("CarStatus", "getCarStatusRaw exception", e)
            } finally {
                findViewById<View>(R.id.pb_loading)?.visibility = View.GONE
            }
        }
    }

    private fun updateUI(status: CarStatus, rawJson: JSONObject) {
        // 行驶里程 → totalOdometer（显示"40212.5 km"）
        val tvMileage = findViewById<TextView>(R.id.tv_mileage)
        tvMileage?.text = if (status.totalOdometer > 0)
            "%.1f km".format(status.totalOdometer) else "-- km"

        // ====== 解析各项状态 ======

        // 车锁 → doorLock（0=已锁, 1=未锁）
        val doorLock = rawJson.optInt("doorLock", 0)
        val doorLocked = doorLock == 0

        // 车门 → leftFrontDoorStatus / rightFrontDoorStatus（0=关闭, 1=打开）
        val lfDoor = rawJson.optInt("leftFrontDoorStatus", 0)
        val rfDoor = rawJson.optInt("rightFrontDoorStatus", 0)
        val allDoorsClosed = lfDoor == 0 && rfDoor == 0

        // 车窗 → leftFrontDoorrWindow / rightFrontDoorrWindow（0=关闭, 1=打开）
        val lfWindow = rawJson.optInt("leftFrontDoorrWindow", 0)
        val rfWindow = rawJson.optInt("rightFrontDoorrWindow", 0)
        val allWindowsClosed = lfWindow == 0 && rfWindow == 0

        // 后备箱 → trunkStatus（0=关闭, 1=打开）
        val trunkOpen = rawJson.optInt("trunkStatus", 0) == 1

        // 车灯 → lowBeam（0=关闭, 1=打开）
        val lowBeam = rawJson.optInt("lowBeam", 0)
        val lightsOff = lowBeam == 0

        // 钥匙电量 → keyAlarm（2=正常, 其他=异常）
        val keyNormal = rawJson.optInt("keyAlarm", 2) == 2

        // 胎压 → lfTirePressure / rfTirePressure / lrTirePressure / rrTirePressure
        updateTirePressure(rawJson)

        // ====== 更新状态行 ======
        setStatusRow(R.id.tv_label_lock, R.id.tv_value_lock, "车锁",
            if (doorLocked) "已闭锁" else "已解锁", !doorLocked)
        setStatusRow(R.id.tv_label_door, R.id.tv_value_door, "车门",
            if (allDoorsClosed) "已关闭" else "已开启", !allDoorsClosed)
        setStatusRow(R.id.tv_label_window, R.id.tv_value_window, "车窗",
            if (allWindowsClosed) "已关闭" else "已开启", !allWindowsClosed)
        setStatusRow(R.id.tv_label_trunk, R.id.tv_value_trunk, "后备箱",
            if (trunkOpen) "已开启" else "已关闭", trunkOpen)
        setStatusRow(R.id.tv_label_light, R.id.tv_value_light, "车灯",
            if (lightsOff) "已关闭" else "已开启", !lightsOff)
        setStatusRow(R.id.tv_label_key, R.id.tv_value_key, "钥匙电量",
            if (keyNormal) "正常" else "电量不足", !keyNormal)
    }

    private fun setStatusRow(labelId: Int, valueId: Int, label: String, value: String, isAbnormal: Boolean) {
        val labelTv = findViewById<TextView>(labelId) ?: return
        val valueTv = findViewById<TextView>(valueId) ?: return
        labelTv.text = label
        valueTv.text = value
        valueTv.setTextColor(
            resources.getColor(
                if (isAbnormal) R.color.warning else R.color.text_primary,
                null
            )
        )
    }

    /** 将原始数值转为 Bar 单位：>50 视为 kPa 除以 100，否则保持不变 */
    private fun toBar(raw: Double): Double = if (raw > 50) raw / 100.0 else raw

    private fun updateTirePressure(rawJson: JSONObject) {
        val tires = mapOf(
            R.id.tv_tire_lf to listOf(
                "lfTyrePressure", "lfTirePressure", "tirePressureLF", "tirePressureFl", "flTirePressure",
                "lfPressure", "pressureLF", "flPressure", "pressureFL",
                "lf", "FL", "leftFront", "frontLeft", "tireFL"
            ),
            R.id.tv_tire_rf to listOf(
                "rfTyrePressure", "rfTirePressure", "tirePressureRF", "tirePressureFr", "frTirePressure",
                "rfPressure", "pressureRF", "frPressure", "pressureFR",
                "rf", "FR", "rightFront", "frontRight", "tireFR"
            ),
            R.id.tv_tire_lr to listOf(
                "lrTyrePressure", "lrTirePressure", "tirePressureLR", "tirePressureRl", "rlTirePressure",
                "lrPressure", "pressureLR", "rlPressure", "pressureRL",
                "lr", "RL", "leftRear", "rearLeft", "tireRL"
            ),
            R.id.tv_tire_rr to listOf(
                "rrTyrePressure", "rrTirePressure", "tirePressureRR", "tirePressureRr", "rrTirePressure",
                "rrPressure", "pressureRR", "rrPressure", "pressureRR",
                "rr", "RR", "rightRear", "rearRight", "tireRR"
            )
        )

        // 递归搜索 JSON 中所有包含 tire/tyre/pressure 的对象
        val candidateMap = mutableMapOf<String, Double>()
        collectTireCandidates(rawJson, "", candidateMap)

        // 预解析 tyrePressure / tirePressure 子对象
        val tyreObj: JSONObject? = try {
            val tpRaw = rawJson.opt("tyrePressure") ?: rawJson.opt("tirePressure")
            when (tpRaw) {
                is JSONObject -> tpRaw
                is String -> if (tpRaw.isNotBlank()) JSONObject(tpRaw) else null
                else -> null
            }
        } catch (_: Exception) { null }

        for ((resId, keys) in tires) {
            val tv = findViewById<TextView>(resId) ?: continue
            var rawValue: Double? = null

            // 1) 顶层字段
            if (rawValue == null) {
                rawValue = keys.firstNotNullOfOrNull { key ->
                    val v = rawJson.optDouble(key, Double.NaN)
                    if (!v.isNaN() && v >= 0) v else null
                }
            }
            // 2) tyrePressure / tirePressure 子对象
            if (rawValue == null && tyreObj != null) {
                for (key in keys) {
                    val v = tyreObj.optDouble(key, Double.NaN)
                    if (!v.isNaN() && v >= 0) { rawValue = v; break }
                }
            }
            // 3) 递归搜索结果
            if (rawValue == null) {
                val positionKey = when (resId) {
                    R.id.tv_tire_lf -> "lf"
                    R.id.tv_tire_rf -> "rf"
                    R.id.tv_tire_lr -> "lr"
                    R.id.tv_tire_rr -> "rr"
                    else -> ""
                }
                for ((k, v) in candidateMap) {
                    val kl = k.lowercase()
                    if (positionKey in kl && (kl.contains("tire") || kl.contains("tyre") || kl.contains("pressure"))) {
                        rawValue = v; break
                    }
                }
            }
            // 4) 纯数字字符串兜底
            if (rawValue == null) {
                val tpStr = rawJson.optString("tyrePressure",
                    rawJson.optString("tirePressure", ""))
                if (tpStr.isNotBlank() && tpStr.replace(".", "").all { it.isDigit() }) {
                    rawValue = tpStr.toDoubleOrNull()
                }
            }

            // 统一单位换算：kPa (>50) → Bar (÷100)
            tv.text = if (rawValue != null && rawValue > 0)
                "%.1f Bar".format(toBar(rawValue)) else "-- Bar"
        }
    }

    /** 递归收集 JSON 中值为 Double 且 key 包含 tire/tyre/pressure 的键值对 */
    private fun collectTireCandidates(obj: Any, prefix: String, out: MutableMap<String, Double>) {
        when (obj) {
            is JSONObject -> {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val child = obj.opt(key)
                    val path = if (prefix.isEmpty()) key else "$prefix.$key"
                    when (child) {
                        is Double, is Int -> {
                            val kl = key.lowercase()
                            if (kl.contains("tire") || kl.contains("tyre") || kl.contains("pressure")) {
                                out[path] = (child as Number).toDouble()
                            }
                        }
                        is String -> {
                            val kl = key.lowercase()
                            if (kl.contains("tire") || kl.contains("tyre") || kl.contains("pressure")) {
                                child.toDoubleOrNull()?.let { out[path] = it }
                            }
                        }
                        is JSONObject -> collectTireCandidates(child, path, out)
                    }
                }
            }
        }
    }

    /** 递归收集所有 key 中包含 tire/tyre/pressure 的键路径（用于 debug） */
    private fun collectAllTireKeys(obj: Any, prefix: String, out: MutableList<String>) {
        when (obj) {
            is JSONObject -> {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val child = obj.opt(key)
                    val path = if (prefix.isEmpty()) key else "$prefix.$key"
                    val kl = key.lowercase()
                    if (kl.contains("tire") || kl.contains("tyre") || kl.contains("pressure")) {
                        out.add("$path = ${child}")
                    }
                    if (child is JSONObject) {
                        collectAllTireKeys(child, path, out)
                    }
                }
            }
        }
    }

}
