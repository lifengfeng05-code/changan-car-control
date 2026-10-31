package com.changancar.control

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 崩溃兜底：把上一次未捕获异常的堆栈落盘，下次启动时弹窗展示（可一键复制）。
 *
 * 目的：没有 USB / adb 的场景下也能拿到崩溃堆栈，避免"闪退但看不出原因"。
 */
object CrashReporter {

    private const val FILE_NAME = "last_crash.txt"

    fun install(ctx: Context) {
        val app = ctx.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val ts = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                val text = buildString {
                    appendLine("time: $ts")
                    appendLine("thread: ${thread.name}")
                    appendLine("device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL} / API ${android.os.Build.VERSION.SDK_INT}")
                    appendLine("version: ${appVersion(app)}")
                    appendLine(throwable.stackTraceToString())
                }
                File(app.filesDir, FILE_NAME).writeText(text)
            }
            previous?.uncaughtException(thread, throwable) ?: kotlin.system.exitProcess(10)
        }
    }

    private fun appVersion(ctx: Context): String = runCatching {
        val pi = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
        "${pi.versionName}(${if (android.os.Build.VERSION.SDK_INT >= 28) pi.longVersionCode else pi.versionCode.toLong()})"
    }.getOrDefault("?")

    /** 读取并删除上一次崩溃记录 */
    fun take(ctx: Context): String? {
        val f = File(ctx.filesDir, FILE_NAME)
        if (!f.exists()) return null
        val text = runCatching { f.readText() }.getOrNull()
        runCatching { f.delete() }
        return text
    }

    /** 有记录就弹窗（点"复制"可把堆栈发给开发者） */
    fun showIfAny(activity: Activity) {
        val text = take(activity) ?: return
        val ctx = activity
        runCatching {
            AlertDialog.Builder(ctx)
                .setTitle("上次运行崩溃了")
                .setMessage(text.take(2000))
                .setPositiveButton("复制") { _, _ ->
                    val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("crash", text))
                }
                .setNegativeButton("关闭", null)
                .show()
        }
    }
}
