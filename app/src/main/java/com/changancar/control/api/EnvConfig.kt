package com.changancar.control.api

import android.content.Context
import com.changancar.control.CarControlApplication

/**
 * 网关环境 + 请求约定常量。
 *
 * 数据来源：官方 APK 内 `src/config/env.js` / `env-object.js` 原样还原
 * （webpack eval 打包泄露的 sourceURL 里带回了原始源码）。
 *
 *   DEBUG                 dev-m           http://tspdemo.changan.com.cn
 *   DEBUG_NO_NET_DEBUG    pre-m           https://pre-m.iov.changan.com.cn
 *   TSP_TEST              test-m          https://test-m.iov.changan.com.cn
 *   TSP_Tencent           cloud.incallapi https://cloud.incallapi.changan.com.cn
 *   RELEASE               m.iov           https://m.iov.changan.com.cn
 */
enum class ChanganEnv(val key: String, val label: String, val baseUrl: String) {
    DEBUG("DEBUG", "开发 dev-m", "http://tspdemo.changan.com.cn"),
    PRE("DEBUG_NO_NET_DEBUG", "预生产 pre-m", "https://pre-m.iov.changan.com.cn"),
    TEST("TSP_TEST", "测试 test-m", "https://test-m.iov.changan.com.cn"),
    TENCENT("TSP_Tencent", "腾讯云 cloud.incallapi", "https://cloud.incallapi.changan.com.cn"),
    RELEASE("RELEASE", "正式 m.iov", "https://m.iov.changan.com.cn");

    companion object {
        fun ofKey(key: String?): ChanganEnv =
            entries.firstOrNull { it.key == key } ?: RELEASE
    }
}

object EnvConfig {

    private const val PREF_ENV = "gateway_env"
    private const val PREF_BASE_URL = "gateway_base_url"

    @Volatile
    private var env: ChanganEnv = ChanganEnv.RELEASE

    /** 原 App 的 localStorage.baseUrl 覆盖（推送唤醒时由原生写入），这里等价保留 */
    @Volatile
    private var baseUrlOverride: String? = null

    /** 业务网关，等价于原 http.js 里的 `baseurl` */
    val baseUrl: String
        get() {
            val o = baseUrlOverride
            return if (o.isNullOrBlank()) env.baseUrl else o
        }

    val currentEnv: ChanganEnv get() = env

    /** ostsp 网关：原 oshineRequest 对 /driverCenter/、/openService/ 前缀强制切域名 */
    const val OSTSP_BASE = "https://ostsp.changan.com.cn"

    /** 请求头 vcs-app-id：uni(全量) / inCall / kaicheng / qiyuan / mazda(马自达改版) */
    const val APP_ID = "uni"

    /** OAuth 刷新固定 client_id（来自 APK 内 /cac/api/v1/oauth2/refresh_token 调用串） */
    const val OAUTH_CLIENT_ID = "bce34639784c4b159e7ebeda9a5d13bb"

    /** 车系列表编码，v3 车列表接口必传 */
    const val BRAND_CODES = "CHANGAN,CaNewEnergy,CHANGAN_EV"

    const val TIMEOUT_CONNECT_S = 15L
    const val TIMEOUT_READ_S = 15L
    const val TIMEOUT_WRITE_S = 10L

    fun hostFor(path: String): String =
        if (path.contains("/driverCenter/") || path.contains("/openService/")) OSTSP_BASE else baseUrl

    fun url(path: String): String = hostFor(path) + path

    // ---------------- 持久化 ----------------

    fun load(ctx: Context) {
        val p = ctx.getSharedPreferences(CarControlApplication.PREFS_NAME, Context.MODE_PRIVATE)
        env = ChanganEnv.ofKey(p.getString(PREF_ENV, ChanganEnv.RELEASE.key))
        baseUrlOverride = p.getString(PREF_BASE_URL, null)
    }

    fun select(ctx: Context, target: ChanganEnv) {
        env = target
        ctx.getSharedPreferences(CarControlApplication.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(PREF_ENV, target.key).apply()
    }

    fun overrideBaseUrl(ctx: Context, url: String?) {
        baseUrlOverride = url?.takeIf { it.isNotBlank() }
        ctx.getSharedPreferences(CarControlApplication.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(PREF_BASE_URL, baseUrlOverride).apply()
    }

    /** isNev：0 燃油 / 1 新能源。原 App 用字符串存在 localStorage 里 */
    fun isNev(ctx: Context): String =
        ctx.getSharedPreferences(CarControlApplication.PREFS_NAME, Context.MODE_PRIVATE)
            .getString("is_nev", "0") ?: "0"

    fun setIsNev(ctx: Context, v: String) {
        ctx.getSharedPreferences(CarControlApplication.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString("is_nev", v).apply()
    }
}
