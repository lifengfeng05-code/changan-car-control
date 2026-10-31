package com.changancar.control

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.view.View
import android.graphics.drawable.BitmapDrawable
import java.io.File
import java.io.FileOutputStream

object BgHelper {
    const val PREFS_BG = "bg_prefs"
    const val KEY_BG_PATH = "bg_path"
    const val KEY_BG_PATH_LOGIN = "bg_path_login"
    const val KEY_BG_PATH_MAIN = "bg_path_main"

    // ---- 原有方法（向后兼容，不再被其他类调用） ----

    fun getBackgroundPath(ctx: Context): String? {
        return ctx.getSharedPreferences(PREFS_BG, Context.MODE_PRIVATE)
            .getString(KEY_BG_PATH, null)
    }

    fun pickIntent(): Intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        type = "image/*"
    }

    fun saveAndApply(ctx: Context, uri: android.net.Uri, view: View): Boolean {
        return try {
            val bgDir = File(ctx.filesDir, "bg")
            bgDir.mkdirs()
            val outFile = File(bgDir, "custom_bg.jpg")
            ctx.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output -> input.copyTo(output) }
            }
            ctx.getSharedPreferences(PREFS_BG, Context.MODE_PRIVATE).edit()
                .putString(KEY_BG_PATH, outFile.absolutePath).apply()
            applyBackground(view, outFile.absolutePath)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun applyBackground(view: View, path: String?) {
        if (path == null) return
        runCatching {
            val bmp = BitmapFactory.decodeFile(path)
            if (bmp != null) {
                view.background = BitmapDrawable(view.resources, bmp)
            }
        }
    }

    // ---- 登录页背景 ----

    fun getLoginBgPath(ctx: Context): String? {
        return ctx.getSharedPreferences(PREFS_BG, Context.MODE_PRIVATE)
            .getString(KEY_BG_PATH_LOGIN, null)
    }

    fun saveLoginBg(ctx: Context, uri: android.net.Uri, view: View): Boolean {
        return try {
            val bgDir = File(ctx.filesDir, "bg")
            bgDir.mkdirs()
            val outFile = File(bgDir, "custom_bg_login.jpg")
            ctx.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output -> input.copyTo(output) }
            }
            ctx.getSharedPreferences(PREFS_BG, Context.MODE_PRIVATE).edit()
                .putString(KEY_BG_PATH_LOGIN, outFile.absolutePath).apply()
            applyLoginBg(view, outFile.absolutePath)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun applyLoginBg(view: View, path: String?) {
        applyBackground(view, path)
    }

    // ---- 控车页背景 ----

    fun getMainBgPath(ctx: Context): String? {
        return ctx.getSharedPreferences(PREFS_BG, Context.MODE_PRIVATE)
            .getString(KEY_BG_PATH_MAIN, null)
    }

    fun saveMainBg(ctx: Context, uri: android.net.Uri, view: View): Boolean {
        return try {
            val bgDir = File(ctx.filesDir, "bg")
            bgDir.mkdirs()
            val outFile = File(bgDir, "custom_bg_main.jpg")
            ctx.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outFile).use { output -> input.copyTo(output) }
            }
            ctx.getSharedPreferences(PREFS_BG, Context.MODE_PRIVATE).edit()
                .putString(KEY_BG_PATH_MAIN, outFile.absolutePath).apply()
            applyMainBg(view, outFile.absolutePath)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun applyMainBg(view: View, path: String?) {
        applyBackground(view, path)
    }
}
