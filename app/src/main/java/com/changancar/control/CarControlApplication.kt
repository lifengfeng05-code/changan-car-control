package com.changancar.control

import android.app.Application
import android.content.Context
import com.changancar.control.api.CarApiClient
import com.changancar.control.api.EnvConfig
import com.changancar.control.model.UserInfo

/**
 * 应用入口 - 管理全局状态
 */
class CarControlApplication : Application() {

    companion object {
        private var instance: CarControlApplication? = null
        
        @JvmStatic
        fun getInstance(): CarControlApplication {
            return instance!!
        }
        
        const val PREFS_NAME = "changan_car_control"
    }

    // 当前用户信息（内存缓存）
    var currentUser: UserInfo? = null
        private set
    
    override fun onCreate() {
        super.onCreate()
        instance = this

        CrashReporter.install(this)

        // 网关环境（开发/预生产/测试/腾讯云/正式）与 baseUrl 覆盖
        EnvConfig.load(this)

        // Debug: 全局API日志抓包目录
        if (CarApiClient.debugDir == null) {
            CarApiClient.debugDir = cacheDir
        }

        // 从本地存储恢复用户信息
        currentUser = loadUserInfo()
        // 让网络层的 token 与登录态一致（刷新后会写回）
        currentUser?.token?.takeIf { it.isNotEmpty() }?.let {
            CarApiClient.saveSession(it, currentUser?.refreshToken)
        }
    }

    /**
     * 保存用户信息到本地
     */
    fun saveUserInfo(user: UserInfo) {
        currentUser = user
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().apply {
            putString("token", user.token)
            putString("phone", user.phone)
            putString("refreshToken", user.refreshToken)
            putLong("loginTime", user.loginTime)
            putString("selectedVin", user.selectedVin)
            putString("selectedCarId", user.selectedCarId)
            apply()
        }
    }

    /**
     * 加载本地保存的用户信息
     */
    fun loadUserInfo(): UserInfo? {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val token = prefs.getString("token", "") ?: ""
        
        return if (token.isNotEmpty()) {
            UserInfo(
                token = token,
                phone = prefs.getString("phone", "") ?: "",
                refreshToken = prefs.getString("refreshToken", "") ?: "",
                loginTime = prefs.getLong("loginTime", 0L),
                selectedVin = prefs.getString("selectedVin", "") ?: "",
                selectedCarId = prefs.getString("selectedCarId", "") ?: ""
            )
        } else {
            null
        }
    }

    /**
     * 清除用户信息（登出）
     */
    fun clearUserInfo() {
        currentUser = null
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().clear().apply()
    }

    /**
     * 检查是否已登录
     */
    fun isLoggedIn(): Boolean {
        return currentUser?.token?.isNotEmpty() == true
    }
}
