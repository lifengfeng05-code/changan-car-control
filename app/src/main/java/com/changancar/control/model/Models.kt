package com.changancar.control.model

// ========================
// 登录相关
// ========================

data class LoginResponse(
    val token: String = "",
    val phone: String = "",
    val expiresIn: Long = 86400,
    val refreshToken: String = ""
)

data class SendCodeResponse(
    val success: Boolean = false,
    val message: String = "",
    val countdown: Int = 60
)

// ========================
// 图形验证码（POST /appserver/api/sms/getImageCode）
// ========================

/**
 * @param imageId  服务端下发的图片 id，发短信时必须原样带回
 * @param base64   JPEG 图像的 base64（不含 data:image 前缀）
 */
data class CaptchaImage(
    val imageId: String = "",
    val base64: String = ""
)

// ========================
// 车辆信息（车辆列表API）
// ========================

data class VehicleInfo(
    val carId: String = "",
    val carName: String = "",
    val confName: String = "",
    val vin: String = "",
    val licensePlate: String = "",
    val brandCode: String = "",
    val isNev: Boolean = false
)

// ========================
// 车辆实时状态（状态API 94字段核心提取）
// ========================

data class CarStatus(
    val vin: String = "",
    val carId: String = "",
    // 门锁
    val doorLock: Int = 0,
    val lockStatus: Int = 0,
    // 引擎
    val engineStatus: String = "",
    // 燃油
    val fuelLeftover: String = "",
    val fuelPercent: Int = -1,
    // 续航里程 (oilMileage)
    val oilMileage: String = "",
    // 里程
    val totalOdometer: Double = 0.0,
    // 车内温度
    val temperature: Int = 25,
    // 胎压（JSON字符串）
    val tyrePressure: String = "",
    // 车窗
    val windowStatus: String = "",
    // 后备箱
    val trunkStatus: String = "",
    // 空调
    val acStatus: String = "",
    // 电池
    val batteryVoltage: Double = 12.6,
    val soc: Int = -1,
    // 位置
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    // 速度
    val speed: Double = 0.0,
    // 更新时间
    val lastUpdateTime: String = ""
) {
    val doorLocked: Boolean get() = doorLock == 0 || lockStatus == 0
    val engineOn: Boolean get() = engineStatus.equals("ON", ignoreCase = true)
    val windowOpen: Boolean get() = windowStatus.equals("OPEN", ignoreCase = true)
    val trunkOpen: Boolean get() = trunkStatus.equals("OPEN", ignoreCase = true)
    val acOn: Boolean get() = acStatus.equals("ON", ignoreCase = true)

    fun formattedFuel(): String {
        return if (fuelLeftover.isNotEmpty() && fuelLeftover != "0" && fuelLeftover != "0.0") {
            "${fuelLeftover}L"
        } else if (fuelPercent > 0) "${fuelPercent}%" else "--"
    }

    fun formattedMileage(): String = if (totalOdometer > 0) "%.0f km".format(totalOdometer) else "--"
    fun formattedOilMileage(): String = if (oilMileage.isNotEmpty() && oilMileage != "0") "${oilMileage}km" else formattedFuel()
    fun doorStatusText(): String = if (doorLocked) "已闭锁" else "已解锁"
    fun engineStatusText(): String = if (engineOn) "运行中" else "熄火"

    /**
     * 解析 tyrePressure JSON 字符串，提取所有轮胎压力数值（自动识别 bar/kPa 并统一为 bar），
     * 只要有一个胎压 < 2.0 bar 就返回 false
     */
    fun isTyrePressureOk(): Boolean {
        if (tyrePressure.isEmpty()) return false
        val json = try {
            org.json.JSONObject(tyrePressure)
        } catch (_: Exception) {
            // 非 JSON → 检查是否包含"异常"关键词
            return !tyrePressure.contains("异常")
        }
        val numbers = mutableListOf<Double>()
        collectNumbers(json, numbers)
        if (numbers.isEmpty()) return false
        return numbers.all { v ->
            val bar = if (v > 10) v / 100.0 else v
            bar >= 2.0
        }
    }

    private fun collectNumbers(obj: org.json.JSONObject, out: MutableList<Double>) {
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val value = obj.opt(key)
            when (value) {
                is Int -> out.add(value.toDouble())
                is Double -> out.add(value)
                is Long -> out.add(value.toDouble())
                is String -> value.toDoubleOrNull()?.let { out.add(it) }
                is org.json.JSONObject -> collectNumbers(value, out)
            }
        }
    }
}

// ========================
// PIN控车流程
// ========================

data class ControlResult(
    val success: Boolean,
    val command: String,
    val message: String = "",
    val taskId: String = "",
    val errorCode: String = "",
    val executeTime: Long = System.currentTimeMillis()
)

enum class ControlCommand(val cmdType: String, val label: String) {
    LOCK("0101", "闭锁"),
    UNLOCK("0102", "解锁"),
    WINDOW_UP("0103", "升窗"),
    WINDOW_DOWN("0104", "降窗"),
    TRUNK("0105", "后备箱"),
    ENGINE("0106", "发动机"),
    CAMERA_IN("0107", "车内拍照"),
    CAMERA_OUT("0108", "车外拍照"),
    FLASH_LIGHT("0109", "闪灯"),
    SUNROOF("010A", "天窗"),
    LIFT_SUNROOF("010B", "天窗翘起"),
    WINDOW_SLIT("010C", "车窗微开"),
    HORN("010D", "鸣笛"),
    LIGHT_SHOW_ON("010E", "灯光秀开"),
    LIGHT_SHOW_OFF("010F", "灯光秀关"),
    CLOSE_ENGINE("0111", "熄火"),
    OPEN_AIR("OpenAir", "打开空调"),
    CLOSE_AIR("CloseAir", "关闭空调")
}

// ========================
// 用户信息
// ========================

data class UserInfo(
    var token: String = "",
    var phone: String = "",
    var refreshToken: String = "",
    var loginTime: Long = 0L,
    var selectedVin: String = "",
    var selectedCarId: String = ""
)

// ========================
// 流量余额（对齐智能小安 /app2/api/mall/digital/balance/app 响应）
// 字段兼容多套别名：flowUnit/unit/balanceUnit/remainFlowUnit 等
// ========================

data class FlowBalance(
    val totalFlow: String = "",
    val remainFlow: String = "",
    val unit: String = "",
    val validPeriod: String = "",
    val status: String = ""
)

// ========================
// 安全密钥响应（GET /app2/api/v2/security/key）
// ========================

data class SecurityKeyResponse(
    val publicKey: String = "",
    val keyId: String = "",
    val algorithm: String = "RSA"
)

// ========================
// 控制历史条目（GET /appserver/api/car/getControlActionHistory）
// ========================

data class ControlHistoryItem(
    val taskId: String = "",
    val carId: String = "",
    val vin: String = "",
    val command: String = "",
    val commandLabel: String = "",
    val result: String = "",
    val status: String = "",
    val createTime: String = ""
)

// ========================
// 媒体文件信息（GET /appserver/api/file/getMediaFilesByTaskId）
// ========================

data class MediaFile(
    val fileId: String = "",
    val taskId: String = "",
    val fileName: String = "",
    val fileUrl: String = "",
    val fileType: String = "",
    val fileSize: Long = 0,
    val createTime: String = ""
)

// ========================
// 车辆权限（GET /app2/api/car/perms）
// ========================

/**
 * @param codes 权限码集合，如 car_condition / car_manage / car_dg / basic
 * @param canControl 是否含 car_control —— 没有它就只能看车况，控车会被判越权
 * @param sharedPermId 非空说明这车是"共享给我"的，不是本账号绑定的
 */
data class CarPerms(
    val codes: List<String> = emptyList(),
    val canControl: Boolean = false,
    val sharedPermId: String = "",
    val startTime: String = ""
)
