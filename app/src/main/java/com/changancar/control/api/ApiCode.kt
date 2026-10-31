package com.changancar.control.api

import org.json.JSONObject

/**
 * 响应码与统一响应封装。
 *
 * 来源：官方 APK `@changan-incall_shared/axios/http.js` 响应拦截器（已还原源码）。
 *
 * | code            | 含义                    | 官方处理                                  |
 * |-----------------|-------------------------|-------------------------------------------|
 * | 0 / success=true| 成功                    | 直接返回 data                             |
 * | 2 / 46000       | token 过期(且 success=false) | 刷新 token → 重放原请求；并发请求排队  |
 * | 1005            | 单点登录被踢            | 清会话 + 跳登录                           |
 * | -1000           | 静默错误                | 不弹 toast                                |
 * | 1314            | 强提示业务错误          | 强制弹窗                                  |
 * | 其它            | 业务失败                | 弹 msg 后抛异常                           |
 */
object ApiCode {
    const val OK = 0
    const val KICKED = 1005          // 单点登录
    const val SILENT = -1000         // 静默
    const val FORCE_TOAST = 1314     // 强制提示
    val TOKEN_EXPIRED = intArrayOf(2, 46000)

    fun isTokenExpired(code: Int): Boolean = code == 2 || code == 46000
    fun isKicked(code: Int): Boolean = code == KICKED
}

/** 控车需要先输入控车码（UI 层弹输入框） */
class ControlNeedPinException : Exception("请先输入控车码")

/** 控车被风控拦截（1004），需要用短信码走 /app2/api/control/auth 授权 */
class ControlNeedSmsException(message: String) : Exception(message)

class ApiException(
    val code: Int = -1,
    override val message: String = "接口异常",
    val raw: String? = null
) : Exception(message) {

    val isTokenExpired: Boolean get() = ApiCode.isTokenExpired(code)
    val isKicked: Boolean get() = ApiCode.isKicked(code)
    val isSilent: Boolean get() = code == ApiCode.SILENT
}

/** 解析网关统一响应：{ code, msg/message, success, data } */
object Envelope {

    fun code(json: JSONObject): Int = json.optString("code", "-1").toIntOrNull() ?: json.optInt("code", -1)

    fun msg(json: JSONObject): String =
        json.optString("msg").ifBlank { json.optString("message") }

    fun ok(json: JSONObject): Boolean {
        val c = code(json)
        val success = json.optBoolean("success", c == ApiCode.OK)
        return success && c == ApiCode.OK
    }

    /** success=false 且 code 属于 token 过期族 —— 官方拦截器的判定条件 */
    fun tokenExpired(json: JSONObject): Boolean {
        val c = code(json)
        return !json.optBoolean("success", true) && (c == 2 || c == 46000)
    }

    fun data(json: JSONObject): JSONObject? = json.optJSONObject("data")

    fun dataArray(json: JSONObject): org.json.JSONArray? = json.optJSONArray("data")
}
