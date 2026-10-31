package com.changancar.control.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.util.LruCache
import android.view.MotionEvent
import android.view.View
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.tan

/**
 * 极简瓦片地图：直接用高德栅格瓦片自绘，**不需要 SDK、不需要 API Key**。
 *
 * 瓦片源：`https://webrd0{1-4}.is.autonavi.com/appmaptile?lang=zh_cn&size=1&scale=1&style=8&x&y&z`
 * （真机/PC 实测 200，PNG；style=6 是卫星图，JPEG）
 *
 * 坐标系：高德瓦片是 GCJ-02。车辆接口返回的是 WGS-84，所以外部要先 [wgsToGcj] 再传进来
 * （官方 APK 里 `libJni_wgs2gcj.so` 就是干这个的）。
 */
class TileMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    companion object {
        private const val TILE = 256
        private const val MIN_ZOOM = 3
        private const val MAX_ZOOM = 18

        /** 高德栅格瓦片（style=8 标准路网） */
        fun tileUrl(z: Int, x: Int, y: Int): String {
            val s = (abs(x + y) % 4) + 1
            return "https://webrd0$s.is.autonavi.com/appmaptile?lang=zh_cn&size=1&scale=1&style=8&x=$x&y=$y&z=$z"
        }

        /** WGS-84 → GCJ-02（国内地图纠偏标准算法） */
        fun wgsToGcj(lat: Double, lng: Double): Pair<Double, Double> {
            val a = 6378245.0
            val ee = 0.00669342162296594323
            if (lng < 72.004 || lng > 137.8347 || lat < 0.8293 || lat > 55.8271) return lat to lng
            fun transformLat(x: Double, y: Double): Double {
                var ret = -100.0 + 2.0 * x + 3.0 * y + 0.2 * y * y + 0.1 * x * y + 0.2 * Math.sqrt(abs(x))
                ret += (20.0 * sin(6.0 * x * PI) + 20.0 * sin(2.0 * x * PI)) * 2.0 / 3.0
                ret += (20.0 * sin(y * PI) + 40.0 * sin(y / 3.0 * PI)) * 2.0 / 3.0
                ret += (160.0 * sin(y / 12.0 * PI) + 320 * sin(y * PI / 30.0)) * 2.0 / 3.0
                return ret
            }

            fun transformLng(x: Double, y: Double): Double {
                var ret = 300.0 + x + 2.0 * y + 0.1 * x * x + 0.1 * x * y + 0.1 * Math.sqrt(abs(x))
                ret += (20.0 * sin(6.0 * x * PI) + 20.0 * sin(2.0 * x * PI)) * 2.0 / 3.0
                ret += (20.0 * sin(x * PI) + 40.0 * sin(x / 3.0 * PI)) * 2.0 / 3.0
                ret += (150.0 * sin(x / 12.0 * PI) + 300.0 * sin(x / 30.0 * PI)) * 2.0 / 3.0
                return ret
            }

            val dLat0 = transformLat(lng - 105.0, lat - 35.0)
            val dLng0 = transformLng(lng - 105.0, lat - 35.0)
            val radLat = lat / 180.0 * PI
            var magic = sin(radLat)
            magic = 1 - ee * magic * magic
            val sqrtMagic = Math.sqrt(magic)
            val dLat = (dLat0 * 180.0) / ((a * (1 - ee)) / (magic * sqrtMagic) * PI)
            val dLng = (dLng0 * 180.0) / (a / sqrtMagic * cos(radLat) * PI)
            return (lat + dLat) to (lng + dLng)
        }
    }

    private var centerLat = 30.65
    private var centerLng = 104.06
    private var zoom = 16

    private val cache = object : LruCache<String, Bitmap>(64) {
        override fun sizeOf(key: String, value: Bitmap): Int = 1
    }
    private val pending = HashSet<String>()
    private val pool = Executors.newFixedThreadPool(4)

    private val tilePaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E94560") }
    private val markerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }

    fun setCenter(lat: Double, lng: Double, gcj: Boolean = true) {
        val p = if (gcj) lat to lng else wgsToGcj(lat, lng)
        centerLat = p.first
        centerLng = p.second
        invalidate()
    }

    fun setZoom(z: Int) {
        zoom = z.coerceIn(MIN_ZOOM, MAX_ZOOM)
        invalidate()
    }

    fun zoomBy(delta: Int) = setZoom(zoom + delta)

    fun currentZoom(): Int = zoom

    /* ---------- 经纬度 ↔ 世界像素 ---------- */

    private fun worldSize(z: Int): Double = TILE.toDouble() * 2.0.pow(z)

    private fun lngToPx(lng: Double, z: Int): Double = (lng + 180.0) / 360.0 * worldSize(z)

    private fun latToPx(lat: Double, z: Int): Double =
        (1.0 - ln(tan(lat * PI / 180.0) + 1.0 / cos(lat * PI / 180.0)) / PI) / 2.0 * worldSize(z)

    private fun pxToLng(px: Double, z: Int): Double = px / worldSize(z) * 360.0 - 180.0

    private fun pxToLat(py: Double, z: Int): Double {
        val n = PI - 2.0 * PI * py / worldSize(z)
        return 180.0 / PI * atan(sinh(n))
    }

    /* ---------- 绘制 ---------- */

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val centerPxX = lngToPx(centerLng, zoom)
        val centerPyY = latToPx(centerLat, zoom)

        val left = centerPxX - cx
        val top = centerPyY - cy

        val x0 = Math.floor(left / TILE).toInt()
        val y0 = Math.floor(top / TILE).toInt()
        val x1 = Math.floor((left + width) / TILE).toInt()
        val y1 = Math.floor((top + height) / TILE).toInt()

        val maxIndex = (1 shl zoom) - 1
        for (tx in x0..x1) {
            for (ty in y0..y1) {
                if (ty < 0 || ty > maxIndex) continue
                val wrappedX = ((tx % (maxIndex + 1)) + (maxIndex + 1)) % (maxIndex + 1)
                val bmp = cache.get(tileKey(wrappedX, ty, zoom))
                val dx = (tx * TILE - left).toFloat()
                val dy = (ty * TILE - top).toFloat()
                if (bmp != null) {
                    canvas.drawBitmap(bmp, null, android.graphics.RectF(dx, dy, dx + TILE, dy + TILE), tilePaint)
                } else {
                    // 占位底色，避免闪白
                    canvas.drawRect(dx, dy, dx + TILE, dy + TILE,
                        Paint().apply { color = Color.parseColor("#EAEDF1") })
                    requestTile(wrappedX, ty, zoom)
                }
            }
        }

        // 中心车辆标记（水滴形）
        val r = 18f
        val path = Path().apply {
            moveTo(cx, cy - r * 2.1f)
            lineTo(cx - r, cy - r * 0.7f)
            lineTo(cx + r, cy - r * 0.7f)
            close()
        }
        canvas.drawPath(path, markerPaint)
        canvas.drawCircle(cx, cy - r * 0.55f, r * 0.75f, markerPaint)
        canvas.drawCircle(cx, cy - r * 0.55f, r * 0.75f, markerStroke)
    }

    private fun tileKey(x: Int, y: Int, z: Int) = "$z/$x/$y"

    private fun requestTile(x: Int, y: Int, z: Int) {
        val key = tileKey(x, y, z)
        synchronized(pending) {
            if (cache.get(key) != null || pending.contains(key)) return
            pending.add(key)
        }
        pool.execute {
          try {
            var bmp: Bitmap? = null
            var lastErr = ""
            for (scheme in listOf("https", "http")) {
                try {
                    val url = tileUrl(z, x, y).replaceFirst("https://", "$scheme://")
                    val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 8000
                        readTimeout = 8000
                        instanceFollowRedirects = true
                        setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 9) ChanganCarControl")
                        setRequestProperty("Referer", "https://www.amap.com/")
                    }
                    val code = conn.responseCode
                    val bytes = conn.inputStream.use { it.readBytes() }
                    android.util.Log.d("TileMap", "$scheme $code ${bytes.size}B  z=$z x=$x y=$y")
                    bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    conn.disconnect()
                    if (bmp != null) break
                } catch (e: Throwable) {
                    lastErr = "${e.javaClass.simpleName}: ${e.message}"
                    android.util.Log.w("TileMap", "$scheme FAIL z=$z x=$x y=$y $lastErr")
                }
            }
            if (bmp == null) android.util.Log.w("TileMap", "give up z=$z x=$x y=$y $lastErr")
            synchronized(pending) { pending.remove(key) }
            val b = bmp
            if (b != null) {
                cache.put(key, b)
                postInvalidate()
            }
          } catch (t: Throwable) {
              android.util.Log.w("TileMap", "tile task crashed: ${t.javaClass.simpleName} ${t.message}")
              synchronized(pending) { pending.remove(key) }
          }
        }
    }

    /* ---------- 手势 ---------- */

    private var lastX = 0f
    private var lastY = 0f
    private var downX = 0f
    private var downY = 0f
    private var moved = false
    private var lastTapTime = 0L

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastX = event.x; lastY = event.y
                downX = event.x; downY = event.y
                moved = false
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = event.x - lastX
                val dy = event.y - lastY
                if (abs(event.x - downX) > 12 || abs(event.y - downY) > 12) moved = true
                val px = lngToPx(centerLng, zoom) - dx
                val py = latToPx(centerLat, zoom) - dy
                centerLng = pxToLng(px, zoom)
                centerLat = pxToLat(py, zoom)
                lastX = event.x; lastY = event.y
                invalidate()
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (!moved) {
                    val now = System.currentTimeMillis()
                    if (now - lastTapTime < 300) {
                        zoomBy(1)
                        lastTapTime = 0
                    } else {
                        lastTapTime = now
                    }
                }
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        pool.shutdownNow()
        cache.evictAll()
    }
}
