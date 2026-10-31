package com.changancar.control.api

import android.content.Context
import com.changancar.control.CarControlApplication
import com.changancar.control.model.*
import com.changancar.control.utils.CryptoUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

/**
 * 车联网网关客户端。
 *
 * 协议全部以官方 APK 内还原出的 `@changan-incall_shared/axios/http.js` 为准：
 *
 *  1. 请求头只带 `vcs-app-id`（该版本没有 sign/appid/appSecret 头；
 *     CryptoUtils 里那套 SHA256 签名属于旧版/其它产品线，已标注废弃）
 *  2. token / deviceId / isNev / client_id 注入 **query string**；
 *     POST 的业务参数同样走 query（axios `params` 行为），body 为空
 *  3. 响应 `code`：0 成功；`success=false` 且 code ∈ {2,46000} = token 过期 → 刷新后重放；
 *     1005 = 单点登录；-1000 = 静默；1314 = 强提示
 *  4. `/driverCenter/`、`/openService/` 前缀走 ostsp 网关
 */
object CarApiClient {

    /**
     * 控车码（= 官方「控车 PIN」，6 位）。
     * 真机实测：/app2/api/control/execute 的第一个校验就是 pinVerifyCode（缺了直接 40005），
     * 所以控车必须先有它；官方 App 里设置过一次即可。
     */
    private const val PREF_CONTROL_PIN = "control_pin"

    var controlPin: String
        get() = prefs().getString(PREF_CONTROL_PIN, "") ?: ""
        set(value) = prefs().edit().putString(PREF_CONTROL_PIN, value).apply()

    fun clearControlPin() = prefs().edit().remove(PREF_CONTROL_PIN).apply()

    /** 用户信息（换 VCS token 用）；接口清单未收录，手工登记 */
    private const val API_USER_INFO_V2 = "/app2/api/v2/user/info"

    private const val PREF_TOKEN = "user_token"
    private const val PREF_REFRESH = "user_refresh_token"
    private const val PREF_DEVICE_ID = "device_id"
    private const val PREF_CLIENT_ID = "client_id"

    private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
    private val FORM_MEDIA = "application/x-www-form-urlencoded".toMediaType()

    /** 打开后所有原始响应写入该目录（排障用） */
    @Volatile
    var debugDir: File? = null

    @Volatile
    var lastError: String? = null

    /** 最近一次控车请求/响应（PIN 已脱敏），用于排障对照官方 App */
    @Volatile
    var lastControlDebug: String = ""

    // ================================================================
    // 环境 / 标识
    // ================================================================

    private fun prefs() =
        CarControlApplication.getInstance()
            .getSharedPreferences(CarControlApplication.PREFS_NAME, Context.MODE_PRIVATE)

    /** 设备号（持久化，等价官方 deviceId） */
    val deviceId: String by lazy {
        val p = prefs()
        p.getString(PREF_DEVICE_ID, null)?.takeIf { it.isNotBlank() } ?: run {
            val id = UUID.randomUUID().toString().replace("-", "")
            p.edit().putString(PREF_DEVICE_ID, id).apply()
            id
        }
    }

    /** client_id（官方形态 android_<uuid>） */
    val clientId: String by lazy {
        val p = prefs()
        p.getString(PREF_CLIENT_ID, null)?.takeIf { it.startsWith("android_") } ?: run {
            val id = "android_" + UUID.randomUUID().toString().replace("-", "")
            p.edit().putString(PREF_CLIENT_ID, id).apply()
            id
        }
    }

    fun isNev(): String = EnvConfig.isNev(CarControlApplication.getInstance())

    fun setNev(nev: Boolean) =
        EnvConfig.setIsNev(CarControlApplication.getInstance(), if (nev) "1" else "0")

    @Volatile
    private var pubKeyCache: String? = null

    @Volatile
    private var activeToken: String = ""

    fun currentToken(): String {
        if (activeToken.isNotBlank()) return activeToken
        activeToken = prefs().getString(PREF_TOKEN, "") ?: ""
        return activeToken
    }

    fun saveSession(token: String, refreshToken: String? = null) {
        if (token != activeToken) pubKeyCache = null   // 换账号后公钥缓存要失效
        activeToken = token
        val e = prefs().edit().putString(PREF_TOKEN, token)
        if (!refreshToken.isNullOrBlank()) e.putString(PREF_REFRESH, refreshToken)
        e.apply()
    }

    fun refreshTokenStored(): String = prefs().getString(PREF_REFRESH, "") ?: ""

    fun clearSession() {
        activeToken = ""
        pubKeyCache = null
        prefs().edit().remove(PREF_TOKEN).remove(PREF_REFRESH).apply()
    }

    // ================================================================
    // OkHttp
    // ================================================================

    private val trustAll: Array<TrustManager> = arrayOf(object : X509TrustManager {
        override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
        override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
        override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
    })

    /**
     * 注意：**不要**在这里 removeProvider("BC"/"BouncyCastle")。
     * 那会让 Android 的默认 SSLContext（Conscrypt DefaultSSLContextImpl）构造失败，
     * 表现为 HttpsURLConnection 抛
     * `NoSuchAlgorithmException: Error constructing implementation` 甚至 AssertionError，
     * 进而任何非 OkHttp 的网络请求（瓦片地图、WebView 下载）全挂。
     */
    private val sslContext: SSLContext by lazy {
        runCatching {
            SSLContext.getInstance("TLSv1.2").apply { init(arrayOf(), trustAll, SecureRandom()) }
        }.getOrElse {
            SSLContext.getInstance("TLS").apply { init(arrayOf(), trustAll, SecureRandom()) }
        }
    }

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(EnvConfig.TIMEOUT_CONNECT_S, TimeUnit.SECONDS)
            .readTimeout(EnvConfig.TIMEOUT_READ_S, TimeUnit.SECONDS)
            .writeTimeout(EnvConfig.TIMEOUT_WRITE_S, TimeUnit.SECONDS)
            .sslSocketFactory(sslContext.socketFactory, trustAll[0] as X509TrustManager)
            .hostnameVerifier { _, _ -> true }
            .addInterceptor(
                HttpLoggingInterceptor { android.util.Log.d("CarApi", it) }
                    .apply { level = HttpLoggingInterceptor.Level.BASIC }
            )
            .build()
    }

    private val refreshMutex = Mutex()

    // ================================================================
    // 请求管线
    // ================================================================

    private fun buildUrl(path: String, params: Map<String, String?>): String {
        val sb = StringBuilder(EnvConfig.url(path))
        var first = true
        params.forEach { (k, v) ->
            if (v == null) return@forEach
            sb.append(if (first) '?' else '&')
            first = false
            sb.append(URLEncoder.encode(k, "UTF-8")).append('=').append(URLEncoder.encode(v, "UTF-8"))
        }
        return sb.toString()
    }

    private fun Request.Builder.changanHeaders(token: String?): Request.Builder = apply {
        header("vcs-app-id", EnvConfig.APP_ID)
        header("Accept", "application/json")
        if (!token.isNullOrBlank()) header("X-VCS-User-Token", token)
    }

    private fun dump(name: String, text: String) {
        val dir = debugDir ?: return
        runCatching { File(dir, "$name.json").writeText(text) }
    }

    private class RawResp(val httpCode: Int, val body: String) {
        fun json(): JSONObject = runCatching { JSONObject(body) }.getOrElse { JSONObject() }
    }

    private suspend fun call(
        path: String,
        params: Map<String, String?>,
        token: String?,
        post: Boolean,
        jsonBody: JSONObject? = null,
        formBody: Map<String, String>? = null
    ): RawResp = withContext(Dispatchers.IO) {
        val url = buildUrl(path, params)
        val builder = Request.Builder().url(url).changanHeaders(token)
        val req: Request = if (jsonBody != null) {
            builder.post(jsonBody.toString().toRequestBody(JSON_MEDIA))
                .header("Content-Type", "application/json").build()
        } else if (formBody != null) {
            // 官方控车链路必须是 form-urlencoded；传 JSON 会报「缺少必填参数：carId」
            val encoded = formBody.entries.joinToString("&") { (k, v) ->
                URLEncoder.encode(k, "UTF-8") + "=" + URLEncoder.encode(v, "UTF-8")
            }
            builder.post(encoded.toRequestBody(FORM_MEDIA))
                .header("Content-Type", "application/x-www-form-urlencoded").build()
        } else if (post) {
            builder.post("".toRequestBody(FORM_MEDIA))
                .header("Content-Type", "application/x-www-form-urlencoded").build()
        } else {
            builder.get().build()
        }
        val resp = client.newCall(req).execute()
        val body = resp.body?.string() ?: "{}"
        dump("api_" + path.replace('/', '_').take(50), body)
        RawResp(resp.code, body)
    }

    /** 统一请求：token 过期自动刷新重放；业务失败抛 [ApiException] */
    private suspend fun exec(
        path: String,
        params: MutableMap<String, String?> = mutableMapOf(),
        token: String? = currentToken(),
        post: Boolean = ApiEndpoints.METHODS[path] != "GET",
        jsonBody: JSONObject? = null,
        formBody: Map<String, String>? = null,
        retried: Boolean = false
    ): JSONObject {
        val p = LinkedHashMap<String, String?>()
        p.putAll(params)
        // 用最新的 token：刷新后调用方可能还持有旧值，这里统一取 currentToken()
        val useToken = if (token != null) currentToken().ifBlank { token } else null
        useToken?.takeIf { it.isNotBlank() }?.let { p["token"] = it }
        if (p["deviceId"] == null) p["deviceId"] = deviceId
        if (p["isNev"] == null) p["isNev"] = isNev()

        val raw = try {
            call(path, p, useToken, post, jsonBody, formBody)
        } catch (e: Exception) {
            lastError = "网络异常: ${e.message}"
            throw ApiException(-1, lastError!!)
        }

        if (raw.httpCode == 401) throw ApiException(ApiCode.KICKED, "登录态失效(HTTP 401)", raw.body)

        val json = raw.json()
        val code = Envelope.code(json)
        val msg = Envelope.msg(json).ifBlank { "接口异常($code)" }

        if (Envelope.tokenExpired(json)) {
            if (retried) throw ApiException(code, msg, raw.body)
            val fresh = refreshAccessToken()
            if (fresh.isBlank()) throw ApiException(code, "登录已过期，请重新登录", raw.body)
            android.util.Log.d("CarApi", "token 已刷新，重放 $path")
            return exec(path, params, fresh, post, jsonBody, formBody, retried = true)
        }

        if (Envelope.ok(json)) return json

        lastError = msg
        throw ApiException(code, msg, raw.body)
    }

    /** 刷新 access_token（单飞） */
    suspend fun refreshAccessToken(): String = refreshMutex.withLock {
        val rt = refreshTokenStored().ifBlank { currentToken() }
        if (rt.isBlank()) return@withLock ""
        val params = mutableMapOf<String, String?>(
            "client_id" to EnvConfig.OAUTH_CLIENT_ID,
            "refresh_token" to rt
        )
        val raw = runCatching { call(ApiEndpoints.Cac.REFRESH_TOKEN, params, rt, post = false) }
            .getOrNull() ?: return@withLock ""
        val json = raw.json()
        val token = json.optString("access_token")
            .ifBlank { Envelope.data(json)?.optString("access_token").orEmpty() }
        if (token.isBlank()) {
            android.util.Log.w("CarApi", "刷新失败: ${raw.body.take(200)}")
            return@withLock ""
        }
        saveSession(token, json.optString("refresh_token").ifBlank { rt })
        token
    }

    // ================================================================
    // 登录
    // ================================================================

    /**
     * 图形验证码：POST /appserver/api/sms/getImageCode
     * 返回 data.id（imageId）与 data.code（JPEG 的 base64）。
     * 官方流程必须先取图，否则发码接口会直接 500（"内部服务器错误"）。
     */
    suspend fun getImageCode(mobile: String = ""): Result<CaptchaImage> = safe {
        val json = exec(
            ApiEndpoints.Sms.GETIMAGECODE,
            mutableMapOf("mobile" to mobile.takeIf { it.isNotBlank() }),
            token = null
        )
        val d = Envelope.data(json) ?: throw ApiException(-1, "未取到图形验证码")
        val id = firstNonBlank(d, "id", "imageId")
        val img = firstNonBlank(d, "code", "image")
        if (id.isBlank() || img.isBlank()) throw ApiException(-1, "图形验证码格式异常")
        CaptchaImage(id, img)
    }

    /**
     * 发送登录验证码：**POST /app2/api/user/login/code?mobile=**
     *
     * 逆向确证（cubeScenePro 登录页源码 `nb = t => J_({url:"/app2/api/user/login/code", params:{mobile:t}})`）：
     *   login/code 是「发验证码」，只收 mobile，**不需要图形验证码**。
     *   图形验证码那条 sendVerifyCodeWithImage 用于换绑手机号等场景。
     *
     * 之前的实现把两者用反了：拿 login/code 当登录、拿 sendVerifyCodeWithImage 当发码，
     * 于是「点登录」被服务端当成「重新发码」，才出现“短信验证码发送频率超过限制”。
     */
    suspend fun sendSmsCode(phone: String): Result<SendCodeResponse> = safe {
        val json = exec(
            ApiEndpoints.User.CODE,
            mutableMapOf("mobile" to phone),
            token = null
        )
        SendCodeResponse(
            true,
            Envelope.msg(json).ifBlank { "验证码已发送" },
            json.optInt("countdown", 60)
        )
    }

    /**
     * 带图形验证码的发码通道（换绑手机号等风控场景）：
     * POST /appserver/api/sms/sendVerifyCodeWithImage?mobile=&imageCode=&imageId=&usage=
     * 正常登录不需要它。
     */
    suspend fun sendSmsCodeWithImage(
        phone: String,
        imageCode: String,
        imageId: String,
        usage: String = "login"
    ): Result<SendCodeResponse> = safe {
        val json = exec(
            ApiEndpoints.Sms.SENDVERIFYCODEWITHIMAGE,
            mutableMapOf(
                "mobile" to phone,
                "imageCode" to imageCode,
                "imageId" to imageId,
                "usage" to usage
            ),
            token = null
        )
        SendCodeResponse(
            true,
            Envelope.msg(json).ifBlank { "验证码已发送" },
            json.optInt("countdown", 60)
        )
    }

    /**
     * 短信验证码登录：**POST /app2/api/oauth2login/token/stageOne?mobile=&vercode=**
     *   → data.access_token
     * 再用该 token 调 GET /app2/api/v2/user/info 换 VCS token（官方登录页就是两步），
     * 换不到就直接用 access_token。
     */
    suspend fun smsLogin(phone: String, smsCode: String): Result<LoginResponse> = safe {
        val stage = exec(
            ApiEndpoints.Oauth2login.STAGEONE,
            mutableMapOf("mobile" to phone, "vercode" to smsCode),
            token = null
        )
        val d = Envelope.data(stage) ?: stage
        val accessToken = d.optString("access_token").ifBlank { d.optString("token") }
        if (accessToken.isBlank()) {
            throw ApiException(-1, Envelope.msg(stage).ifBlank { "登录失败：未返回 access_token" }, stage.toString())
        }
        val refresh = d.optString("refresh_token")

        // 第二步：用 access_token 换业务 token（失败不影响登录，只是沿用 access_token）
        var sessionToken = accessToken
        runCatching {
            val info = exec(API_USER_INFO_V2, token = accessToken, post = false)
            val idata = Envelope.data(info) ?: info
            val vcs = idata.optString("token")
            if (vcs.isNotBlank()) sessionToken = vcs
        }

        saveSession(sessionToken, refresh.ifBlank { accessToken })
        LoginResponse(sessionToken, phone, d.optLong("expires_in", 86400L), refresh)
    }

    /** 密码登录（契约未完全确证，保留但默认不用） */
    suspend fun loginByPassword(mobile: String, password: String): Result<LoginResponse> = safe {
        val pem = getSecurityKey(mobile).getOrElse {
            throw ApiException(-1, "获取加密公钥失败: ${it.message}")
        }
        val encrypted = CryptoUtils.encryptRsaPkcs1(password, pem)
        val json = exec(
            ApiEndpoints.User.SERCRET_LOGIN_SOLID,
            mutableMapOf(
                "phone" to mobile,
                "password" to encrypted,
                "enKeyId" to "1",
                "refreshToken" to ""
            ),
            token = null,
            post = true
        )
        toLoginResponse(mobile, json)
    }

    private fun toLoginResponse(phone: String, json: JSONObject): LoginResponse {
        val d = Envelope.data(json) ?: json
        val token = d.optString("access_token").ifBlank { d.optString("token") }
        if (token.isBlank()) throw ApiException(-1, Envelope.msg(json).ifBlank { "登录失败" }, json.toString())
        val refresh = d.optString("refresh_token")
        saveSession(token, refresh)
        return LoginResponse(token, phone, d.optLong("expires_in", 86400L), refresh)
    }

    /** 控车 PIN 的 RSA 密文（公钥来自 /app2/api/security/key，1024-bit，PKCS#1 v1.5） */
    private suspend fun encryptControlPin(pin: String): String {
        // 每次现取，不缓存：公钥会轮换，用旧公钥加密会回 -1000「密钥已过期」
        val pem = runCatching { getSecurityKey("", currentToken()).getOrThrow() }
            .getOrNull()
            ?: throw ApiException(-1, "获取控车公钥失败（security/key 需要 token 或 mobile）")
        return CryptoUtils.encryptRsaPkcs1(pin, pem)
    }

    /**
     * 极速车控：唤醒 T-BOX（车主账号才允许，共享号会回 code 4 越权）。
     * 真机实证：车主 token + tuid → {"code":0,"msg":"唤醒下发成功"}；剩余次数可用
     * [getRemainWakeupTimes] 查（当时是 5 次）。相邻两次唤醒间隔需 > 60s。
     */
    suspend fun wakeUpTbox(token: String, carId: String, tuid: String): Result<String> = safe {
        val json = exec(
            "/api/car/wakeupTu",
            mutableMapOf("carId" to carId, "tuid" to tuid),
            token = token
        )
        Envelope.msg(json).ifBlank { "唤醒已下发" }
    }

    /** 剩余唤醒次数（极速车控配额） */
    suspend fun getRemainWakeupTimes(token: String, carId: String, tuid: String): Result<Int> = safe {
        val json = exec(
            "/api/car/getRemainWakeupTimes",
            mutableMapOf("carId" to carId, "tuid" to tuid),
            token = token
        )
        Envelope.data(json)?.let { if (it.has("wakeupTimes")) it.optInt("wakeupTimes") else json.optInt("data", -1) }
            ?: json.optInt("data", -1)
    }

    /** 主动续期（保留旧签名） */
    suspend fun tokenRefresh(refreshToken: String): Result<LoginResponse> = safe {
        saveSession(currentToken(), refreshToken)
        val t = refreshAccessToken()
        if (t.isBlank()) throw ApiException(-1, "Token 续期失败，请重新登录")
        LoginResponse(t, "", 86400L, refreshTokenStored())
    }

    /** 账号信息：POST /appserver/api/user/getUserInfoByToken */
    suspend fun getUserInfo(token: String = currentToken()): Result<JSONObject> = safe {
        exec(ApiEndpoints.User.GETUSERINFOBYTOKEN, token = token)
    }

    // ================================================================
    // 车辆
    // ================================================================

    /** 车辆列表：GET /app2/api/v3/user/cars-by-brand-codes（v2 的 /app2/api/user/cars 已废弃） */
    suspend fun getVehicleList(token: String): Result<List<VehicleInfo>> = safe {
        val json = exec(
            ApiEndpoints.User.CARS_BY_BRAND_CODES,
            mutableMapOf("brandCodes" to EnvConfig.BRAND_CODES),
            token = token,
            post = false
        )
        val arr = Envelope.dataArray(json) ?: JSONArray()
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val series = firstNonBlank(o, "seriesName", "carName")
            val conf = firstNonBlank(o, "confName", "seriesCode")
            VehicleInfo(
                carId = o.optString("carId"),
                carName = listOf(series, conf).filter { it.isNotBlank() }.joinToString(" ")
                    .ifBlank { firstNonBlank(o, "carName", "modelName") },
                confName = conf,
                vin = o.optString("vin"),
                licensePlate = firstNonBlank(o, "plateNumber", "licensePlate"),
                brandCode = firstNonBlank(o, "brandCode", "modelCode"),
                isNev = o.optString("isNev", "0") in listOf("1", "true")
            )
        }
    }

    /**
     * 当前账号对该车的权限包：GET /app2/api/car/perms
     *
     * 返回示例（真机，共享来的车）：
     *   perms = [car_manual, car_condition, car_dg, basic]
     *   sharedPermId = 1969273747707207680
     *
     * 注意：**控车需要 car_control**。共享用户默认没有它，此时
     *   /api/car/controlAuth → {"code":4,"msg":"越权操作"}
     *   /app2/api/control/execute → {"code":10,"msg":"指令发送异常，请重试[4000]!"}
     * 即"越权"被包装成了下发失败，光看错误码会以为是车离线。
     */
    suspend fun getCarPerms(token: String, carId: String): Result<CarPerms> = safe {
        val json = exec(
            ApiEndpoints.Car.PERMS,
            mutableMapOf("carId" to carId),
            token = token,
            post = false
        )
        val d = Envelope.data(json) ?: json
        val arr = d.optJSONArray("perms") ?: JSONArray()
        val codes = (0 until arr.length()).mapNotNull { i ->
            arr.optJSONObject(i)?.optString("code")?.takeIf { it.isNotBlank() }
        }
        CarPerms(
            codes = codes,
            canControl = codes.contains("car_control"),
            sharedPermId = d.optString("sharedPermId"),
            startTime = d.optString("startTime")
        )
    }

    /** 车辆详情：GET /app2/api/car/detail（v3 车型走 /app2/api/v3/car/detail） */
    suspend fun getCarDetail(token: String, carId: String): Result<JSONObject> = safe {
        exec(
            ApiEndpoints.Car.DETAIL,
            mutableMapOf("carId" to carId, "type" to isNev()),
            token = token,
            post = false
        )
    }

    suspend fun getCarStatus(token: String, carId: String): Result<CarStatus> =
        getCarStatusRaw(token, carId).map { it.first }

    /** 车况：POST /app2/api/car/data (carId, keys=*) */
    suspend fun getCarStatusRaw(token: String, carId: String): Result<Pair<CarStatus, JSONObject>> = safe {
        var lastEx: Exception? = null
        repeat(3) { attempt ->
            try {
                // 真机实测：车况接口只接受 POST，GET 会回 40005「请求方法不支持：GET」
                val json = exec(
                    ApiEndpoints.Car.DATA,
                    mutableMapOf("carId" to carId, "keys" to "*"),
                    token = token,
                    post = true
                )
                val data = Envelope.data(json) ?: JSONObject()
                return@safe parseCarStatus(carId, data) to data
            } catch (e: ApiException) {
                if (e.isTokenExpired || e.isKicked) throw e
                lastEx = e
                if (attempt < 2) delay(800L)
            }
        }
        throw (lastEx ?: ApiException(-1, "获取车况失败"))
    }

    /**
     * 车况字段映射 —— 依据**真机返回**（/app2/api/car/data，170+ 字段）+ 官方 H5 的判定逻辑。
     *
     * 官方判定（DevApp chunk-22b36e0e 源码）：
     *   车门  driverDoor / leftRearDoor / passengerDoor / rightRearDoor : 0=关 1=开
     *   车窗  diverWindow / leftRearWindow / passengerWindow / rightRearWindow : **1=关**，其它=开
     *   天窗 sunroof : 0=关；后备箱 trunk : 0=关
     * 其余直接用真机字段：fuelLeftover(45.0L) / remainedOilMile(650km) / remainingFuel(100%)
     *   totalOdometer(43533.2) / lf|rf|lr|rrTyrePressure(kPa) / lat,lng / engineSpeed / gpsTime
     */
    private fun parseCarStatus(carId: String, d: JSONObject): CarStatus {
        fun i(k: String, def: Int = 0) = d.optInt(k, def)
        fun s(k: String, def: String = "") = d.optString(k, def)
        fun f(k: String, def: Double = 0.0) = d.optDouble(k, def)

        // 门：0=关
        val doorsClosed = i("driverDoor") == 0 && i("leftRearDoor") == 0 &&
                i("passengerDoor") == 0 && i("rightRearDoor") == 0
        // 窗：云端 TLV 里 0=关、1=开（真机实测四窗全 0，且聚合字段 window="0"）
        val windowsClosed = i("diverWindow") == 0 && i("leftRearWindow") == 0 &&
                i("passengerWindow") == 0 && i("rightRearWindow") == 0
        val sunroofClosed = i("sunroof") == 0
        val trunkClosed = i("trunk") == 0

        // 真机实测：这台车 engineStatus 恒为 2（不是运行状态位），只有 engineSpeed 能判发动机。
        // 停机瞬间会有几十转的残留，用 50 转做阈值。
        val engineRunning = i("engineSpeed") > 50

        val air = d.optJSONObject("air")
        val acOn = (air?.optString("status") ?: s("airStatus")) in listOf("1", "2", "3")

        val tyre = JSONObject().apply {
            put("lf", i("lfTyrePressure"))
            put("rf", i("rfTyrePressure"))
            put("lr", i("lrTyrePressure"))
            put("rr", i("rrTyrePressure"))
        }

        // 车门/车窗/后备箱/天窗任一未关好 → 视为"未锁好"
        val allLocked = doorsClosed && trunkClosed && sunroofClosed

        return CarStatus(
            vin = s("vin"),
            carId = carId.ifBlank { s("carId") },
            doorLock = if (doorsClosed) 0 else 1,
            lockStatus = if (allLocked) 1 else 0,
            engineStatus = if (engineRunning) "ON" else "OFF",
            fuelLeftover = d.optDouble("fuelLeftover", -1.0).let { if (it >= 0) String.format("%.1f", it) else "" },
            fuelPercent = i("remainingFuel", -1),
            oilMileage = s("remainedOilMile").ifBlank { s("oilMileage") },
            totalOdometer = f("totalOdometer", d.optDouble("totalMileage", 0.0)),
            temperature = air?.optString("temperature")?.toIntOrNull()
                ?: i("airConditioningSetTemperature", i("environmentalTemp", 25)),
            tyrePressure = tyre.toString(),
            windowStatus = if (windowsClosed) "CLOSE" else "OPEN",
            trunkStatus = if (trunkClosed) "CLOSE" else "OPEN",
            acStatus = if (acOn) "ON" else "OFF",
            batteryVoltage = f("batteryVoltage", 12.6),
            soc = i("batteryPercent", -1),
            latitude = f("lat"),
            longitude = f("lng"),
            speed = f("speed", f("vehicleSpeed", 0.0)),
            lastUpdateTime = s("gpsTime").ifBlank { s("lastUpdatedTime").ifBlank { s("terminalTime") } }
        )
    }

    // ================================================================
    // 控车
    // ================================================================

    /**
     * 下发控车指令 + 轮询结果。
     *
     * @param cmdType 云端 cmd（UnLockDoor）/ 旧 hex（0101）/ UI label（解锁），统一经 [ControlCommands.resolve]
     */
    suspend fun executeCommand(
        token: String,
        carId: String,
        cmdType: String,
        pinVerifyCode: String = ""
    ): Result<ControlResult> = safe {
        val spec = ControlCommands.resolve(cmdType)
            ?: throw ApiException(-1, "未知指令: $cmdType")
        if (spec.cmd.isBlank()) {
            throw ApiException(-1, "「${spec.label}」不是云端指令（${spec.channel}）")
        }
        val pin = controlPin.ifBlank { pinVerifyCode }
        if (pin.isBlank()) throw ControlNeedPinException()

        val r = executeControlRaw(carId, spec.cmd, pin)
        val taskId = Envelope.data(r)?.optString("taskId").orEmpty().ifBlank { r.optString("taskId") }
        if (taskId.isBlank()) {
            return@safe ControlResult(true, spec.cmd, "指令已下发（排队长轮询未知）")
        }
        // execute 返回 0 只代表「已入队」，真正执行结果要看车端回执
        val st = pollControlTask(carId, taskId)
        ControlResult(
            success = st.first,
            command = spec.cmd,
            message = st.second,
            taskId = taskId
        )
    }

    /**
     * 控车核心链路（来自第三方 HA 集成的真车实测结论）：
     *
     *   POST /app2/api/control/execute   form-urlencoded
     *        carId + cmd + pin=RSA(控车码) + pinVerifyCode=<一次性凭证>
     *
     *   - pinVerifyCode 由 POST /app2/api/control/createPinVerifyCode?carId= 现取，
     *     形如 "<19位id>::<32位hex>"，**一次一用**；复用会返回 code:10「指令发送异常[4000]」
     *   - 之前我们错把 RSA 密文塞进 pinVerifyCode，所以一直是 4000
     *   - 缺 pin → code:3「输入控车码」；pin 传明文 → code:1「解密失败」
     *   - code:1004「存在账户安全，请输入校验码」→ 必须先用短信码走 /app2/api/control/auth
     *   - code:999「上一条指令尚未执行完成」→ 等 10s 重试
     */
    private suspend fun executeControlRaw(carId: String, cmd: String, plainPin: String): JSONObject {
        val pinEnc = encryptControlPin(plainPin)
        val extra = when (cmd) {
            "SteeringWheelHeating" -> mapOf("steeringWheelHeating" to "0")
            "musicLightShow" -> mapOf("openOrClose" to "1")
            else -> emptyMap()
        }
        var lastCode = -1
        var lastMsg = ""
        for (attempt in 1..3) {
            val vc = createPinVerifyCodeRaw(carId)
            val form = LinkedHashMap<String, String>()
            form["carId"] = carId
            form["cmd"] = cmd
            form["pin"] = pinEnc
            form["pinVerifyCode"] = vc
            form.putAll(extra)
            lastControlDebug = "POST ${ApiEndpoints.Control.EXECUTE} (form)\n  carId=$carId cmd=$cmd pin=RSA(${pinEnc.length}B) vc=${vc.take(12)}…"

            val resp = try {
                exec(ApiEndpoints.Control.EXECUTE, mutableMapOf(), token = currentToken(), post = true, formBody = form)
            } catch (e: ApiException) {
                lastControlDebug += "\n→ code=${e.code} ${e.message}\n  body=${e.raw?.take(240) ?: ""}"
                lastCode = e.code
                lastMsg = e.message
                if (e.code == 1004) throw ControlNeedSmsException(e.message)
                // -1000 密钥已过期：公钥轮换或凭证过期，换新钥+新凭证重试一次
                if (e.code == -1000 && attempt == 1) { delay(300); continue }
                if (e.code == 10) continue          // vc 被消费，换新凭证重试
                if (e.code == 999) { delay(10_000); continue }
                throw e
            }
            lastControlDebug += "\n← ok $resp"
            return resp
        }
        throw ApiException(lastCode, lastMsg.ifBlank { "控车失败" })
    }

    /** 取一次性控车凭证（<id>::<hex>） */
    private suspend fun createPinVerifyCodeRaw(carId: String): String {
        val json = exec(
            ApiEndpoints.Control.CREATEPINVERIFYCODE,
            mutableMapOf(),
            token = currentToken(),
            post = true,
            formBody = mapOf("carId" to carId)
        )
        val vc = json.optString("data").ifBlank { Envelope.data(json)?.optString("data").orEmpty() }
        if (vc.isBlank()) throw ApiException(-1, "取控车凭证失败：${Envelope.msg(json)}")
        return vc
    }

    /** 请求控车短信校验码（1004 风控的正解，1 分钟内只能取一次） */
    suspend fun sendControlSms(mobile: String): Result<String> = safe {
        val json = exec(
            "/app2/api/code/cac/sms",
            mutableMapOf(),
            token = currentToken(),
            post = true,
            formBody = mapOf("mobile" to mobile, "usage" to "carControl")
        )
        Envelope.msg(json).ifBlank { "校验短信已发送" }
    }

    /** 用短信码换会话级控车授权 */
    suspend fun controlAuth(carId: String, authCode: String): Result<String> = safe {
        val json = exec(
            ApiEndpoints.Control.AUTH,
            mutableMapOf(),
            token = currentToken(),
            post = true,
            formBody = mapOf("carId" to carId, "authCode" to authCode)
        )
        Envelope.msg(json).ifBlank { "授权成功" }
    }

    /**
     * 查询指令的车端执行结果：POST /app2/api/car/getControlInfo (carId, id=taskId)
     * handleStatus=Completed 且 handleCode=0 才算真的执行成功。
     */
    suspend fun pollControlTask(
        carId: String,
        taskId: String,
        maxAttempts: Int = 10,
        intervalMs: Long = 1500L
    ): Pair<Boolean, String> {
        var msg = "等待车端回执"
        for (i in 1..maxAttempts) {
            val json = runCatching {
                exec(
                    ApiEndpoints.Car.GETCONTROLINFO,
                    mutableMapOf(),
                    token = currentToken(),
                    post = true,
                    formBody = mapOf("carId" to carId, "id" to taskId)
                )
            }.getOrNull() ?: run { delay(intervalMs); null } ?: continue

            val d = Envelope.data(json) ?: json
            val status = d.optString("handleStatus")
            val code = d.optString("handleCode")
            msg = d.optString("handleStatusDesc").ifBlank { msg }
            android.util.Log.d("CarApi_Ctrl", "task#$taskId [$i] status=$status code=$code $msg")
            if (status.equals("Completed", true)) {
                return (code == "0" || code.isBlank()) to msg
            }
            // RunFailure 立刻出结果，不要继续轮询。
            // 常见：handleCode=1015「车辆当前已处于解锁/闭锁状态」——指令本意已满足，按成功处理。
            if (status.equals("RunFailure", true) || status.equals("Failed", true)) {
                val benign = (code == "1015") || msg.contains("已处于")
                return benign to msg
            }
            delay(intervalMs)
        }
        return false to "车端未回执（$msg）"
    }

    /** 轮询任务结果：POST /api/car/getControlInfoByTaskId (carId, taskId)，约 900ms×12 */
    suspend fun pollTaskResult(
        token: String,
        carId: String,
        taskId: String,
        maxAttempts: Int = 12,
        intervalMs: Long = 900L
    ): ControlResult {
        var lastMsg = "等待车辆响应"
        for (attempt in 1..maxAttempts) {
            delay(intervalMs)
            val json = try {
                exec(
                    ApiEndpoints.Car.GETCONTROLINFOBYTASKID,
                    mutableMapOf("carId" to carId, "taskId" to taskId),
                    token = token
                )
            } catch (e: ApiException) {
                if (e.isTokenExpired || e.isKicked) {
                    return ControlResult(false, "", e.message, taskId, errorCode = e.code.toString())
                }
                lastMsg = e.message
                continue
            }

            val d = Envelope.data(json) ?: json
            val status = firstNonBlank(d, "status", "cmdStatus")
            val msg = firstNonBlank(d, "msg", "result").ifBlank { lastMsg }
            val finish = d.optBoolean("finish", false) ||
                    status.equals("SUCCESS", true) || status.equals("FAILED", true) ||
                    status in listOf("1", "2", "3", "4")
            android.util.Log.d("CarApi_Ctrl", "poll#$attempt status=$status finish=$finish msg=$msg")
            if (finish) {
                val ok = status.equals("SUCCESS", true) || status == "1" || status == "2" ||
                        d.optBoolean("success", false)
                return ControlResult(ok, "", msg, taskId)
            }
            lastMsg = msg
        }
        return ControlResult(false, "", "任务轮询超时：$lastMsg", taskId, errorCode = "TIMEOUT")
    }

    // ================================================================
    // PIN
    // ================================================================

    /** POST /app2/api/control/check-pin */
    suspend fun checkPin(token: String, carId: String, pin: String): Result<Boolean> = safe {
        val json = exec(
            ApiEndpoints.Control.CHECK_PIN,
            mutableMapOf("carId" to carId, "pin" to pin),
            token
        )
        Envelope.data(json)?.optBoolean("pass", false) ?: json.optBoolean("success", true)
    }

    /** POST /app2/api/control/set-pin */
    suspend fun setPin(token: String, carId: String, pin: String, verifyCode: String = ""): Result<Boolean> = safe {
        val p = mutableMapOf<String, String?>("carId" to carId, "pin" to pin)
        if (verifyCode.isNotBlank()) p["verifyCode"] = verifyCode
        exec(ApiEndpoints.Control.SET_PIN, p, token)
        true
    }

    /** POST /app2/api/control/change-pin */
    suspend fun changePin(token: String, carId: String, oldPin: String, newPin: String): Result<Boolean> = safe {
        exec(
            ApiEndpoints.Control.CHANGE_PIN,
            mutableMapOf("carId" to carId, "oldPin" to oldPin, "newPin" to newPin),
            token
        )
        true
    }

    /** POST /app2/api/control/reset-pin */
    suspend fun resetPin(
        token: String,
        carId: String,
        verifyCode: String,
        newPin: String
    ): Result<Boolean> = safe {
        exec(
            ApiEndpoints.Control.RESET_PIN,
            mutableMapOf("carId" to carId, "verifyCode" to verifyCode, "pin" to newPin),
            token
        )
        true
    }

    /** POST /app2/api/control/createPinVerifyCode */
    suspend fun createPinVerifyCode(token: String, phone: String): Result<String> = safe {
        val json = exec(
            ApiEndpoints.Control.CREATEPINVERIFYCODE,
            mutableMapOf("mobile" to phone),
            token
        )
        Envelope.msg(json).ifBlank { "验证码已发送" }
    }

    /** POST /app2/api/v5/control/get-pin-expiration */
    suspend fun getPinExpiration(token: String, carId: String): Result<JSONObject> = safe {
        exec(ApiEndpoints.Control.GET_PIN_EXPIRATION, mutableMapOf("carId" to carId), token)
    }

    // ================================================================
    // 蓝牙钥匙（这两个端点在逆向清单中确认存在；钥匙本体走原生插件）
    // ================================================================

    /** POST /app2/api/bluetooth/auth_code */
    suspend fun checkKeyStatus(token: String, phone: String, carId: String): Result<Boolean> = safe {
        exec(
            ApiEndpoints.Bluetooth.AUTH_CODE,
            mutableMapOf("phone" to phone, "carId" to carId, "usage" to "bluetoothKeyActivate"),
            token
        )
        true
    }

    /** POST /app2/api/bluetooth/check_code */
    suspend fun checkBluetoothAuthCode(token: String, phone: String, authCode: String): Result<JSONObject> = safe {
        exec(
            ApiEndpoints.Bluetooth.CHECK_CODE,
            mutableMapOf(
                "contact" to phone,
                "type" to "sms",
                "authcode" to authCode,
                "usage" to "bluetoothKeyActivate"
            ),
            token
        )
    }

    /**
     * 旧实现里的 CBD 通道探测（cbd-api:9092 / cbd-ma:9093）。
     * 逆向结论：该域名不在官方链路内，钥匙下发由原生 BlueKeyPlugin2 完成。
     * 保留方法仅为兼容旧调用点。
     */
    suspend fun probeCbdChannels(token: String, carId: String, vin: String): Result<JSONObject> =
        Result.failure(
            ApiException(
                -1,
                "CBD 通道不存在于官方链路。蓝牙钥匙请走 BlueKeyPlugin2：" +
                        "securityInit → downloadOwnerKey → connectBleNew → sendBleCommand"
            )
        )

    // ================================================================
    // 其它业务接口
    // ================================================================

    /** RSA 公钥：GET /app2/api/security/key（返回 PEM） */
    suspend fun getSecurityKey(mobile: String = "", token: String? = null): Result<String> = safe {
        // 服务端规则（真机实测）：mobile 或 token 必须有一个，否则回 40005。
        // 登录场景传 mobile；已登录场景（控车加密）传 token。
        val json = exec(
            ApiEndpoints.Security.KEY,
            mutableMapOf("mobile" to mobile.takeIf { it.isNotBlank() }),
            token = token,
            post = false
        )
        val raw = json.optString("data").ifBlank {
            Envelope.data(json)?.optString("publicKey").orEmpty()
        }
        if (raw.isBlank()) throw ApiException(-1, "公钥为空")
        val body = raw.replace("-----BEGIN PUBLIC KEY-----", "")
            .replace("-----END PUBLIC KEY-----", "")
            .replace("\n", "").replace("\r", "").replace(" ", "").trim()
        val padded = when (body.length % 4) {
            2 -> "$body=="
            3 -> "$body="
            else -> body
        }
        "-----BEGIN PUBLIC KEY-----\n$padded\n-----END PUBLIC KEY-----"
    }

    /** 车机流量：GET /app2/api/mall/digital/balance/app */
    suspend fun getFlowBalance(token: String, carId: String): Result<FlowBalance> = safe {
        val json = exec(
            ApiEndpoints.Mall.APP,
            mutableMapOf("carId" to carId),
            token,
            post = false
        )
        val d = Envelope.data(json) ?: json
        FlowBalance(
            totalFlow = firstNonBlank(d, "totalFlow", "balance"),
            remainFlow = firstNonBlank(d, "remainFlow", "leftFlow", "balance"),
            unit = firstNonBlank(d, "flowUnit", "unit", "balanceUnit").ifBlank { "GB" },
            validPeriod = firstNonBlank(d, "validPeriod", "expireTime"),
            status = d.optString("status")
        )
    }

    /** 控车历史：POST /app-apigw/vot-api-server/api/v1/logHistory/cmdLogPage */
    suspend fun getControlHistoryPage(
        token: String,
        carId: String,
        page: Int = 1,
        pageSize: Int = 20
    ): Result<List<ControlHistoryItem>> = safe {
        val json = exec(
            ApiEndpoints.VotApiServer.CMDLOGPAGE,
            mutableMapOf(
                "carId" to carId,
                "pageNum" to page.toString(),
                "pageSize" to pageSize.toString()
            ),
            token
        )
        val data = Envelope.data(json)
        val arr = data?.optJSONArray("list")
            ?: data?.optJSONArray("records")
            ?: Envelope.dataArray(json)
            ?: JSONArray()
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val cmd = firstNonBlank(o, "cmd", "command", "cmdName")
            ControlHistoryItem(
                taskId = firstNonBlank(o, "taskId", "id"),
                carId = carId,
                vin = o.optString("vin"),
                command = cmd,
                commandLabel = ControlCommands.byCmd(cmd)?.label ?: cmd,
                result = firstNonBlank(o, "result", "msg", "failReason"),
                status = firstNonBlank(o, "status", "cmdStatus", "execResult"),
                createTime = firstNonBlank(o, "createTime", "time", "opTime", "execTime")
            )
        }
    }

    /** 兼容旧签名 */
    suspend fun getControlHistory(
        token: String,
        carId: String,
        startTime: String = "",
        endTime: String = ""
    ): Result<List<ControlHistoryItem>> = getControlHistoryPage(token, carId)
        .map { list ->
            list.filter {
                (startTime.isBlank() || it.createTime >= startTime) &&
                        (endTime.isBlank() || it.createTime <= endTime)
            }
        }

    /** 远控拍照产物：POST /appserver/api/file/getMediaFilesByTaskId */
    suspend fun getMediaFiles(token: String, taskId: String): Result<List<MediaFile>> = safe {
        val json = exec(
            ApiEndpoints.File.GETMEDIAFILESBYTASKID,
            mutableMapOf("taskId" to taskId),
            token
        )
        val arr = Envelope.dataArray(json) ?: JSONArray()
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            MediaFile(
                fileId = firstNonBlank(o, "fileId", "id"),
                taskId = taskId,
                fileName = firstNonBlank(o, "fileName", "name"),
                fileUrl = firstNonBlank(o, "fileUrl", "url"),
                fileType = firstNonBlank(o, "fileType", "type"),
                fileSize = o.optLong("fileSize", o.optLong("size", 0L)),
                createTime = firstNonBlank(o, "createTime", "time")
            )
        }
    }

    // ================================================================
    // 非控车数据（全部真机验证过，2026-10-31）
    // ================================================================

    /** 车辆位置：GET /app2/api/car/location → address/city/plateNumber?/lat/lng/speed/gpsTime */
    suspend fun getCarLocation(token: String, carId: String): Result<JSONObject> = safe {
        exec(
            "/app2/api/car/location",
            mutableMapOf("carId" to carId),
            token = token,
            post = false
        ).let { Envelope.data(it) ?: it }
    }

    /** 今日用车报告：GET /app2/api/car-report/car-report-day?queryDay=yyyyMMdd */
    suspend fun getDailyReport(token: String, carId: String, day: String): Result<JSONObject> = safe {
        exec(
            "/app2/api/car-report/car-report-day",
            mutableMapOf("carId" to carId, "queryDay" to day),
            token = token,
            post = false
        ).let { Envelope.data(it) ?: it }
    }

    /** 近半年趋势：GET /app2/api/car-report/car-energy-trend?queryType=1 */
    suspend fun getEnergyTrend(token: String, carId: String, type: Int = 1): Result<JSONObject> = safe {
        exec(
            "/app2/api/car-report/car-energy-trend",
            mutableMapOf("carId" to carId, "queryType" to type.toString()),
            token = token,
            post = false
        ).let { Envelope.data(it) ?: it }
    }

    /** 月报：GET /app2/api/car-report/car-report-month?queryMonth=yyyyMM（无数据时 data 为 {}） */
    suspend fun getMonthlyReport(token: String, carId: String, month: String): Result<JSONObject> = safe {
        exec(
            "/app2/api/car-report/car-report-month",
            mutableMapOf("carId" to carId, "queryMonth" to month),
            token = token,
            post = false
        ).let { Envelope.data(it) ?: it }
    }

    /**
     * 里程排名：GET /app2/api/car-report/mileage-rank-my?month=yyyyMM
     * → cityRank/provinceRank/nationalRank + 百分位 + monthlyMileage
     * （注意参数名是 month，不是 queryMonth）
     */
    suspend fun getMileageRank(token: String, carId: String, month: String): Result<JSONObject> = safe {
        exec(
            "/app2/api/car-report/mileage-rank-my",
            mutableMapOf("carId" to carId, "month" to month),
            token = token,
            post = false
        ).let { Envelope.data(it) ?: it }
    }

    /** 车辆自检结果：POST /appserver/api/carcheck/getCheckResult → score/normalCount/riskCount */
    suspend fun getCheckResult(token: String, carId: String): Result<JSONObject> = safe {
        exec(
            "/appserver/api/carcheck/getCheckResult",
            mutableMapOf("carId" to carId),
            token = token,
            post = true
        ).let { Envelope.data(it) ?: it }
    }

    /** 自检项目树：POST /appserver/api/carcheck/getAllCheckItem */
    suspend fun getAllCheckItem(token: String, carId: String): Result<JSONArray> = safe {
        val json = exec(
            "/appserver/api/carcheck/getAllCheckItem",
            mutableMapOf("carId" to carId),
            token = token,
            post = true
        )
        Envelope.dataArray(json) ?: JSONArray()
    }

    /** 保养记录：GET /mt/uc/api/maintenance/history → data.list[] */
    suspend fun getMaintenanceHistory(token: String, carId: String): Result<JSONArray> = safe {
        val json = exec(
            "/mt/uc/api/maintenance/history",
            mutableMapOf("carId" to carId),
            token = token,
            post = false
        )
        Envelope.data(json)?.optJSONArray("list") ?: Envelope.dataArray(json) ?: JSONArray()
    }

    /** 轨迹开关状态：GET /app2/api/trajectory/status → switchStatus(0 关/1 开) */
    suspend fun getTrajectoryStatus(token: String, carId: String): Result<JSONObject> = safe {
        exec(
            "/app2/api/trajectory/status",
            mutableMapOf("carId" to carId),
            token = token,
            post = false
        ).let { Envelope.data(it) ?: it }
    }

    // ================================================================
    // 工具
    // ================================================================

    private fun firstNonBlank(o: JSONObject, vararg keys: String): String {
        for (k in keys) {
            val v = o.optString(k, "")
            if (v.isNotBlank() && v != "null") return v
        }
        return ""
    }

    /** 把 ApiException 收敛成 Result.failure */
    private inline fun <T> safe(block: () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: ApiException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(ApiException(-1, e.message ?: "请求失败"))
        }
}
