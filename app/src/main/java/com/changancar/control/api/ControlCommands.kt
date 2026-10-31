package com.changancar.control.api

/**
 * 车控指令总表 —— 唯一真值来源。
 *
 * 数据来自官方 APK `assets/control_config.json`（38 条按钮定义，明文）与
 * `assets/zhixing/car_function_config.xml`（页面级功能开关）。
 *
 * 云端只认这 20 个 cmd（区分大小写，`UnLockDoor` 的 L 是大写）：
 *   LockDoor / UnLockDoor / OpenEngine / CloseEngine
 *   OpenWindow / CloseWindow / WindowSlit
 *   OpenDormer / CloseDormer / SkyWindowLiftUp
 *   OpenTrunk / CloseTrunk / SeatHeating / SteeringWheelHeating
 *   OpenFragrance / CloseFragrance
 *   openUltraVioletLight / closeUltraVioletLight
 *   unlockChargingGun / musicLightShow
 *
 * 开关同指令的能力（座椅加热/方向盘加热/香氛/杀菌/灯光秀）靠 `value` 区分档位，
 * 不是两条指令 —— 这是原表里同一 label 出现两次的原因。
 */
enum class CommandChannel {
    /** 云端 TLV/MQTT：POST /app2/api/control/execute */
    CLOUD,

    /** 只能走蓝牙钥匙（BlueKeyPlugin2.sendBleCommand），云端无此 cmd */
    BLE_ONLY,

    /** control_config 里 cmd 为空：原生页面能力（遥控泊车等），不在 H5 侧下发 */
    NATIVE_ONLY,

    /** 旧版本里出现过、当前指令表已无对应项，发出去无效 */
    UNVERIFIED
}

data class CmdSpec(
    /** 云端指令名；空串表示不是云端指令 */
    val cmd: String,
    /** UI 文案（与官方 control_config.json 的 label 一致） */
    val label: String,
    /** 按钮所属能力组（原 configId），用于按车型开关 */
    val group: String? = null,
    /** 是否需要附带 value（档位/开关） */
    val needsValue: Boolean = false,
    val channel: CommandChannel = CommandChannel.CLOUD,
    /** 旧版 hex cmdType 别名（0101 之类），用于兼容早期实现 */
    val legacyTypes: List<String> = emptyList()
)

object ControlCommands {

    /** 官方 38 条按钮按 label 去重后的能力清单 */
    val ALL: List<CmdSpec> = listOf(
        // ---- 门锁 ----
        CmdSpec("UnLockDoor", "解锁", "doorBtn", legacyTypes = listOf("0102")),
        CmdSpec("LockDoor", "闭锁", "doorBtn", legacyTypes = listOf("0101")),

        // ---- 发动机 ----
        CmdSpec("OpenEngine", "启动", "engineBtn", legacyTypes = listOf("0106")),
        CmdSpec("CloseEngine", "熄火", "engineBtn", legacyTypes = listOf("0111")),

        // ---- 车窗（新旧两套指令，都真实存在）----
        CmdSpec("OpenWindow", "降窗", legacyTypes = listOf("0104")),
        CmdSpec("CloseWindow", "关闭车窗", legacyTypes = listOf("0103")),
        CmdSpec("WindowSlit", "车窗留缝", "WindowSeamsBtn", legacyTypes = listOf("010C")),

        // ---- 天窗 ----
        CmdSpec("OpenDormer", "天窗起翘", legacyTypes = listOf("010A")),
        CmdSpec("SkyWindowLiftUp", "天窗起翘(新)", "SkylightWarpingBtn", legacyTypes = listOf("010B")),
        CmdSpec("CloseDormer", "关闭天窗"),

        // ---- 后备箱 ----
        CmdSpec("OpenTrunk", "开后备箱", "trunkBtn", legacyTypes = listOf("0105")),
        CmdSpec("CloseTrunk", "关后备箱", "trunkBtn"),

        // ---- 开关同指令 ----
        CmdSpec("SeatHeating", "座椅加热", "seatBtn", needsValue = true),
        CmdSpec("SteeringWheelHeating", "方向盘加热", "SteeringWheelHeat", needsValue = true),
        CmdSpec("OpenFragrance", "香氛开", "Fragrance"),
        CmdSpec("CloseFragrance", "香氛关", "Fragrance"),
        CmdSpec("openUltraVioletLight", "智能杀菌开", "uvgi"),
        CmdSpec("closeUltraVioletLight", "智能杀菌关", "uvgi"),
        CmdSpec("musicLightShow", "灯光秀", "MusicLightShow", needsValue = true, legacyTypes = listOf("010E", "010F")),

        // ---- 充电 ----
        CmdSpec("unlockChargingGun", "慢充枪解锁", "chargeLock"),

        // ---- 只能走蓝牙 / 原生 ----
        CmdSpec("", "寻车(鸣笛闪灯)", null, channel = CommandChannel.BLE_ONLY, legacyTypes = listOf("010D")),
        CmdSpec("", "全景拍照", null, channel = CommandChannel.NATIVE_ONLY, legacyTypes = listOf("0107")),
        CmdSpec("", "车外拍照", null, channel = CommandChannel.NATIVE_ONLY, legacyTypes = listOf("0108")),
        CmdSpec("", "闪灯", null, channel = CommandChannel.BLE_ONLY, legacyTypes = listOf("0109")),
        CmdSpec("", "遥控泊车", "castingItem", channel = CommandChannel.NATIVE_ONLY),
        CmdSpec("", "远控泊车", "remoteVideoControl", channel = CommandChannel.NATIVE_ONLY),
        CmdSpec("", "开空调", null, channel = CommandChannel.UNVERIFIED, legacyTypes = listOf("OpenAir")),
        CmdSpec("", "关空调", null, channel = CommandChannel.UNVERIFIED, legacyTypes = listOf("CloseAir"))
    )

    /** 云端合法 cmd 集合（20 个） */
    val CLOUD_CMDS: List<String> = ALL.filter { it.channel == CommandChannel.CLOUD && it.cmd.isNotEmpty() }
        .map { it.cmd }

    /** 蓝牙通道额外的指令名（车机侧 BLE 指令集，与云端同名 + 寻车/闪灯） */
    val BLE_CMDS: List<String> = ALL.filter { it.channel == CommandChannel.BLE_ONLY }.map { it.label } +
            listOf("LockDoor", "UnLockDoor", "OpenEngine", "CloseEngine", "OpenTrunk", "CloseTrunk", "FindCar")

    private val byCmdMap: Map<String, CmdSpec> =
        ALL.filter { it.cmd.isNotEmpty() }.associateBy { it.cmd }

    private val byLegacy: Map<String, CmdSpec> =
        ALL.flatMap { spec -> spec.legacyTypes.map { it to spec } }.toMap()

    /** 按云端 cmd 查（大小写敏感，与后端一致；查不到时再做一次忽略大小写匹配便于容错） */
    fun byCmd(cmd: String): CmdSpec? =
        byCmdMap[cmd] ?: ALL.firstOrNull { it.cmd.equals(cmd, ignoreCase = true) }

    /**
     * 把 UI 传入的标识解析成指令。
     * 支持三种入参：真 cmd（UnLockDoor）、旧 hex（0101）、label（解锁）。
     */
    fun resolve(key: String): CmdSpec? =
        byCmd(key)
            ?: byLegacy[key]
            ?: ALL.firstOrNull { it.label == key }
            ?: ALL.firstOrNull { it.cmd.isNotEmpty() && it.cmd.equals(key, ignoreCase = true) }

    /** 云端可下发指令名；解析不出来或非云端返回 null */
    fun cloudCmdOf(key: String): String? =
        resolve(key)?.takeIf { it.channel == CommandChannel.CLOUD && it.cmd.isNotEmpty() }?.cmd

    /**
     * 按车辆能力过滤：官方 `getCarConfig`（ChanganFramePlugin）返回该车可用能力组，
     * 组为 null 的指令（全系都有）始终保留。
     */
    fun visibleFor(availableGroups: Set<String>?): List<CmdSpec> {
        if (availableGroups == null) return ALL
        return ALL.filter { it.group == null || availableGroups.contains(it.group) }
    }

    /** 档位类指令的取值域（UI 用） */
    fun valueRangeFor(cmd: String): IntRange? = when (cmd) {
        "SeatHeating" -> 0..3          // 关/低/中/高
        "SteeringWheelHeating" -> 0..1 // 关/开
        "OpenFragrance", "CloseFragrance" -> 0..3
        "musicLightShow" -> 0..1
        "openUltraVioletLight", "closeUltraVioletLight" -> 0..1
        else -> null
    }
}
