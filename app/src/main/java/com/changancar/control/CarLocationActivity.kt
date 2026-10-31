package com.changancar.control

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.changancar.control.api.CarApiClient
import com.changancar.control.map.TileMapView
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 车辆位置：自绘瓦片地图（高德栅格，免 SDK / 免 Key）+ 地址与外部地图跳转。
 *
 * 坐标处理：接口返回 WGS-84，高德瓦片是 GCJ-02，先用 [TileMapView.wgsToGcj] 纠偏再画，
 * 否则会偏几百米（官方 APK 里的 libJni_wgs2gcj.so 就是干这个）。
 */
class CarLocationActivity : AppCompatActivity() {

    private lateinit var map: TileMapView
    private lateinit var tvAddress: TextView
    private lateinit var tvDetail: TextView
    private lateinit var btnExternal: TextView

    private var lat = 0.0
    private var lng = 0.0
    private var address = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)
        CrashReporter.showIfAny(this)

        map = findViewById(R.id.map_view)
        tvAddress = findViewById(R.id.tv_map_address)
        tvDetail = findViewById(R.id.tv_map_detail)
        btnExternal = findViewById(R.id.btn_map_external)

        lat = intent.getDoubleExtra("latitude", 0.0)
        lng = intent.getDoubleExtra("longitude", 0.0)
        address = intent.getStringExtra("address").orEmpty()

        findViewById<TextView>(R.id.btn_map_back).setOnClickListener { finish() }
        findViewById<TextView>(R.id.btn_map_refresh).setOnClickListener { loadLocation() }
        findViewById<TextView>(R.id.btn_zoom_in).setOnClickListener { map.zoomBy(1) }
        findViewById<TextView>(R.id.btn_zoom_out).setOnClickListener { map.zoomBy(-1) }
        btnExternal.setOnClickListener { openExternalMap() }

        if (lat != 0.0 || lng != 0.0) {
            applyPosition(lat, lng, address, "", "", "")
        }
        loadLocation()
    }

    private fun loadLocation() {
        val user = CarControlApplication.getInstance().currentUser
        val carId = user?.selectedCarId.orEmpty()
        if (user == null || carId.isBlank()) {
            tvAddress.text = "未登录或未选择车辆"
            return
        }
        lifecycleScope.launch {
            val r = CarApiClient.getCarLocation(user.token, carId)
            val d = r.getOrNull()
            if (d == null) {
                tvAddress.text = "定位读取失败：" + (r.exceptionOrNull()?.message ?: "")
                return@launch
            }
            applyPosition(
                d.optDouble("lat", 0.0),
                d.optDouble("lng", 0.0),
                d.optString("address", ""),
                d.optString("city", ""),
                d.optString("gpsTime", ""),
                d.optDouble("speed", 0.0).toString()
            )
        }
    }

    private fun applyPosition(
        wlat: Double,
        wlng: Double,
        addr: String,
        city: String,
        gpsTime: String,
        speed: String
    ) {
        lat = wlat
        lng = wlng
        if (addr.isNotBlank()) address = addr
        map.setCenter(wlat, wlng, gcj = false)   // 传 WGS-84，内部转 GCJ-02
        if (map.currentZoom() < 14) map.setZoom(16)

        tvAddress.text = if (address.isNotBlank()) address else "已定位（无地址文本）"
        val now = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        tvDetail.text = buildString {
            appendLine("城市：${city.ifBlank { "--" }}")
            appendLine(String.format(Locale.US, "坐标(WGS84)：%.6f, %.6f", wlat, wlng))
            appendLine("车速：${speed} km/h   位置时间：${gpsTime.ifBlank { "--" }}")
            append("刷新于 $now    双击/右上按钮缩放，拖动平移")
        }
    }

    private fun openExternalMap() {
        if (lat == 0.0 && lng == 0.0) return
        val gcj = TileMapView.wgsToGcj(lat, lng)
        val name = address.ifBlank { "我的爱车" }
        val amap = Uri.parse(
            "androidamap://viewMap?sourceApplication=ChanganCarControl&poiname=$name" +
                    "&lat=${gcj.first}&lon=${gcj.second}&dev=0"
        )
        val baidu = Uri.parse(
            "baidumap://map/marker?location=${gcj.first},${gcj.second}&title=$name" +
                    "&content=${gcj.first},${gcj.second}&coord_type=gcj02"
        )
        val web = Uri.parse("https://uri.amap.com/marker?position=${gcj.second},${gcj.first}&name=$name")
        for (uri in listOf(amap, baidu, web)) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, uri))
                return
            } catch (_: Exception) {
                // 逐个降级
            }
        }
        tvDetail.text = "没有可用的地图 App"
    }
}
