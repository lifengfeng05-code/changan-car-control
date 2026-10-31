package com.changancar.control

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.changancar.control.api.CarApiClient
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 用车数据：位置 / 今日报告 / 近半年趋势 / 自检 / 保养。
 *
 * 接口全部来自对官方 APK 的逆向清单，并已在真机上逐个验证过返回结构：
 *   GET  /app2/api/car/location
 *   GET  /app2/api/car-report/car-report-day?queryDay=yyyyMMdd
 *   GET  /app2/api/car-report/car-energy-trend?queryType=1
 *   POST /appserver/api/carcheck/getCheckResult
 *   GET  /mt/uc/api/maintenance/history
 */
class MoreActivity : AppCompatActivity() {

    private lateinit var tvLocation: TextView
    private lateinit var tvReport: TextView
    private lateinit var tvTrend: TextView
    private lateinit var tvCheck: TextView
    private lateinit var tvMaintain: TextView
    private lateinit var tvMonth: TextView
    private lateinit var tvRank: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_more)

        CrashReporter.showIfAny(this)

        tvLocation = findViewById(R.id.tv_location)
        tvReport = findViewById(R.id.tv_report)
        tvTrend = findViewById(R.id.tv_trend)
        tvCheck = findViewById(R.id.tv_check)
        tvMaintain = findViewById(R.id.tv_maintain)
        tvMonth = findViewById(R.id.tv_month)
        tvRank = findViewById(R.id.tv_rank)

        val user = CarControlApplication.getInstance().currentUser
        val carId = user?.selectedCarId.orEmpty()
        if (user == null || carId.isBlank()) {
            tvLocation.text = "未登录或未选择车辆"
            return
        }
        val token = user.token

        lifecycleScope.launch { loadLocation(token, carId) }
        lifecycleScope.launch { loadDailyReport(token, carId) }
        lifecycleScope.launch { loadTrend(token, carId) }
        lifecycleScope.launch { loadCheck(token, carId) }
        lifecycleScope.launch { loadMaintain(token, carId) }
        lifecycleScope.launch { loadMonthly(token, carId) }
        lifecycleScope.launch { loadRank(token, carId) }
    }

    /* ---------------- 位置 ---------------- */

    private suspend fun loadLocation(token: String, carId: String) {
        val r = CarApiClient.getCarLocation(token, carId)
        val d = r.getOrNull()
        tvLocation.text = if (d == null) {
            "读取失败：" + (r.exceptionOrNull()?.message ?: "")
        } else {
            val lat = d.optDouble("lat", 0.0)
            val lng = d.optDouble("lng", 0.0)
            val valid = d.optBoolean("validGps", false)
            buildString {
                appendLine("地址：" + d.optString("address", "--"))
                appendLine("城市：" + d.optString("city", "--") + "  " + d.optString("adCode", ""))
                appendLine(String.format(Locale.US, "坐标：%.6f, %.6f%s", lat, lng, if (valid) "" else "（定位无效）"))
                appendLine("速度：" + d.optDouble("speed", 0.0) + " km/h   航向：" + d.optDouble("heading", 0.0) + "°")
                append("更新时间：" + d.optString("gpsTime", "--"))
            }
        }
    }

    /* ---------------- 今日用车报告 ---------------- */

    /**
     * 用车报告：当天的报告要等收车后才会生成，所以从今天开始往前找 7 天，
     * 取最近一天有数据的（真机验证：queryDay=昨天 有完整数据，今天返回 {}）。
     */
    private suspend fun loadDailyReport(token: String, carId: String) {
        val fmt = SimpleDateFormat("yyyyMMdd", Locale.US)
        val labelFmt = SimpleDateFormat("MM-dd", Locale.US)
        var data: org.json.JSONObject? = null
        var usedLabel = ""
        var lastErr: String? = null

        for (back in 0..6) {
            val date = Date(System.currentTimeMillis() - back * 24L * 3600 * 1000)
            val r = CarApiClient.getDailyReport(token, carId, fmt.format(date))
            val body = r.getOrNull()
            if (body != null && body.length() > 0) {
                data = body
                usedLabel = labelFmt.format(date)
                break
            }
            lastErr = r.exceptionOrNull()?.message
        }

        val d = data
        if (d == null) {
            tvReport.text = "近 7 天暂无行车报告（" + (lastErr ?: "未产生行程") + "）"
            return
        }
        val text = buildString {
            if (usedLabel != labelFmt.format(Date())) appendLine("数据日期：$usedLabel")
            appendLine("驾驶评分：" + d.optString("drivingScore", "--") + " 分")
            appendLine("行驶里程：" + d.optString("igniteCumulativeMileage", "--") + " km")
            appendLine("平均油耗：" + d.optString("fuelAvg", "--") + " L/100km")
            appendLine("行驶时长：" + d.optString("parkDrivingHour", "--") + " h")
            appendLine("夜间行驶占比：" + d.optString("nightDrivingHourP", "--") + "%")
            appendLine("疲劳驾驶占比：" + d.optString("fatigueDrivingHourP", "--") + "%")
            append("急加速 / 急减速：" + d.optString("rapidAcceleration", "-") + " / " + d.optString("rapidDeceleration", "-"))
        }
        tvReport.text = text.trimEnd()
    }

    /* ---------------- 近半年趋势 ---------------- */

    private suspend fun loadTrend(token: String, carId: String) {
        val r = CarApiClient.getEnergyTrend(token, carId, 1)
        val d = r.getOrNull()
        if (d == null) {
            tvTrend.text = "读取失败：" + (r.exceptionOrNull()?.message ?: "")
            return
        }
        val dates = d.optJSONArray("dateList") ?: JSONArray()
        val miles = d.optJSONArray("igniteCumulativeMileage") ?: JSONArray()
        val fuels = d.optJSONArray("fuelAvgList") ?: JSONArray()
        if (dates.length() == 0) {
            tvTrend.text = "暂无趋势数据"
            return
        }
        val sb = StringBuilder()
        sb.appendLine("平均油耗 " + d.optString("fuelAvg", "--") + " L/100km（同车系 " + d.optString("seriesFuelAvg", "--") + "）")
        sb.appendLine()
        val maxMile = (0 until miles.length()).maxOfOrNull { miles.optString(it, "0").toDoubleOrNull() ?: 0.0 } ?: 0.0
        for (i in 0 until dates.length()) {
            val ym = dates.optString(i)
            val m = miles.optString(i, "0")
            val f = fuels.optString(i, "-")
            val barLen = if (maxMile > 0) ((m.toDoubleOrNull() ?: 0.0) / maxMile * 16).toInt() else 0
            val bar = "█".repeat(barLen.coerceAtLeast(0))
            sb.appendLine("${ym.take(4)}-${ym.takeLast(2)}  ${m.padStart(5)} km  ${f.padStart(4)} L  $bar")
        }
        tvTrend.text = sb.toString().trimEnd()
    }

    /* ---------------- 自检 ---------------- */

    private suspend fun loadCheck(token: String, carId: String) {
        val r = CarApiClient.getCheckResult(token, carId)
        val d = r.getOrNull()
        tvCheck.text = if (d == null) {
            "读取失败：" + (r.exceptionOrNull()?.message ?: "")
        } else {
            val status = d.optString("status", "")
            val score = d.optInt("score", -1)
            val normal = d.optInt("normalCount", 0)
            val risk = d.optInt("riskCount", 0)
            buildString {
                appendLine("评分：" + if (score >= 0) "$score 分" else "--")
                appendLine("状态：" + when (status) {
                    "normal" -> "正常"
                    "risk" -> "有风险项"
                    else -> status.ifBlank { "--" }
                })
                appendLine("正常项：$normal    风险项：$risk")
                append("检测时间：" + d.optString("checkTime", d.optString("createTime", "--")))
            }
        }
    }

    /* ---------------- 月度报告 ---------------- */

    /**
     * 月报：当月经常没有数据（报告要月末/次月生成），所以逐月往前找最近一个有数据的月份。
     * 真机：202610 → {}，202609 → 完整数据（评分均值 95 / 最高 100 / 圈层 8 / 碳排 0.77%…）
     */
    private suspend fun loadMonthly(token: String, carId: String) {
        val ym = SimpleDateFormat("yyyyMM", Locale.US)
        val label = SimpleDateFormat("yyyy-MM", Locale.US)
        var data: org.json.JSONObject? = null
        var used = ""
        var lastErr: String? = null
        val cal = java.util.Calendar.getInstance()
        for (back in 0..11) {
            val c = cal.clone() as java.util.Calendar
            c.add(java.util.Calendar.MONTH, -back)
            val m = ym.format(c.time)
            val r = CarApiClient.getMonthlyReport(token, carId, m)
            val body = r.getOrNull()
            if (body != null && body.length() > 0) {
                data = body
                used = label.format(c.time)
                break
            }
            lastErr = r.exceptionOrNull()?.message
        }
        val d = data
        if (d == null) {
            tvMonth.text = "近 12 个月暂无月报（" + (lastErr ?: "未生成") + "）"
            return
        }
        tvMonth.text = buildString {
            appendLine("月份：$used")
            appendLine("驾驶评分：平均 " + d.optString("drivingScoreAvg", "--") + " ／ 最高 " + d.optString("drivingScoreMax", "--"))
            appendLine("行驶里程：" + d.optString("igniteCumulativeMileage", "--") + " km")
            appendLine("平均油耗：" + d.optString("fuelAvg", "--") + " L/100km")
            appendLine("碳减排：" + d.optString("carbonEmissionAvg", "--") + " kg（优于 " + d.optString("carbonEmissionAvgP", "-") + "% 车友）")
            appendLine("超越圈层：" + d.optString("circle", "--") + " 个百分点")
            append("最早出行：" + d.optString("earliestTime", "--"))
        }.trimEnd()
    }

    /* ---------------- 里程排名 ---------------- */

    private suspend fun loadRank(token: String, carId: String) {
        val ym = SimpleDateFormat("yyyyMM", Locale.US)
        var d: org.json.JSONObject? = null
        var used = ""
        val cal = java.util.Calendar.getInstance()
        for (back in 0..2) {
            val c = cal.clone() as java.util.Calendar
            c.add(java.util.Calendar.MONTH, -back)
            val m = ym.format(c.time)
            val r = CarApiClient.getMileageRank(token, carId, m)
            val body = r.getOrNull()
            if (body != null && body.optDouble("monthlyMileage", 0.0) > 0.0) {
                d = body
                used = m
                break
            }
        }
        if (d == null) {
            tvRank.text = "暂无排名数据（需要当月有行驶里程）"
            return
        }
        tvRank.text = buildString {
            appendLine("本月里程：" + d.optString("monthlyMileage", "--") + " km（$used）")
            appendLine("城市 " + d.optString("cityName", "-") + " 第 " + d.optString("cityRank", "-") + " 名，超过 "
                    + (d.optDouble("cityPercentile", 0.0) * 100).toInt() + "% 车友")
            appendLine("省内 " + d.optString("provinceName", "-") + " 第 " + d.optString("provinceRank", "-") + " 名，超过 "
                    + (d.optDouble("provincePercentile", 0.0) * 100).toInt() + "% 车友")
            append("全国第 " + d.optString("nationalRank", "-") + " 名，超过 "
                    + (d.optDouble("nationalPercentile", 0.0) * 100).toInt() + "% 车友")
        }.trimEnd()
    }

    /* ---------------- 保养 ---------------- */

    private suspend fun loadMaintain(token: String, carId: String) {
        val r = CarApiClient.getMaintenanceHistory(token, carId)
        val arr = r.getOrNull()
        tvMaintain.text = when {
            arr == null -> {
                val m = r.exceptionOrNull()?.message ?: ""
                if (m.contains("车辆信息获取异常")) {
                    "该功能需要车主本人（已实名）账号 —— 当前是共享/未实名账号，云端拒绝提供保养记录"
                } else "读取失败：$m"
            }
            arr.length() == 0 -> "暂无保养记录"
            else -> buildString {
                for (i in 0 until minOf(arr.length(), 8)) {
                    val o = arr.optJSONObject(i) ?: continue
                    val time = o.optString("maintainTime", "").take(10)
                    val mile = o.optString("maintainMile", "-")
                    val dealer = o.optString("dealerName", "").ifBlank { "—" }
                    val item = o.optString("maintainItem", "").take(28)
                    appendLine("$time   ${mile} km")
                    appendLine("  $dealer")
                    if (item.isNotBlank()) appendLine("  $item")
                }
                if (arr.length() > 8) append("… 共 ${arr.length()} 条记录")
            }.trimEnd()
        }
    }
}
