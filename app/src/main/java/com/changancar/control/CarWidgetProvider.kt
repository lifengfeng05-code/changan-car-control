package com.changancar.control

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.changancar.control.api.CarApiClient
import kotlinx.coroutines.runBlocking

/**
 * 桌面 / 背屏小组件。
 *
 * 小米 17 Pro 的背屏没有第三方 SDK，但它能显示**系统小组件**是公开能力之一
 * （HyperOS 里"背屏小组件"入口，如果系统版本支持的话）。所以这里用标准 AppWidget
 * 实现：显示车况摘要 + 闭锁/解锁/刷新 三个动作，点击直接控车（走 goAsync，不阻塞主线程）。
 */
class CarWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_CONTROL = "com.changancar.control.WIDGET_CONTROL"
        const val ACTION_REFRESH = "com.changancar.control.WIDGET_REFRESH"
        const val EXTRA_CMD = "cmd"

        fun refresh(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, CarWidgetProvider::class.java))
            if (ids.isEmpty()) return
            for (id in ids) mgr.updateAppWidget(id, buildViews(context))
        }

        private fun buildViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_car)
            val user = CarControlApplication.getInstance().currentUser
            if (user == null || user.selectedCarId.isBlank()) {
                views.setTextViewText(R.id.widget_status, "未登录，点一下打开 App")
            }

            views.setOnClickPendingIntent(R.id.widget_refresh, broadcast(context, ACTION_REFRESH, null))
            views.setOnClickPendingIntent(R.id.widget_lock, broadcast(context, ACTION_CONTROL, "LockDoor"))
            views.setOnClickPendingIntent(R.id.widget_unlock, broadcast(context, ACTION_CONTROL, "UnLockDoor"))

            // 点卡片空白 → 打开背屏/迷你控车页
            val open = Intent(context, BackScreenActivity::class.java)
            views.setOnClickPendingIntent(
                R.id.widget_status,
                PendingIntent.getActivity(
                    context, 3, open,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            return views
        }

        private fun broadcast(context: Context, action: String, cmd: String?): PendingIntent {
            val i = Intent(context, CarWidgetProvider::class.java).apply {
                this.action = action
                if (cmd != null) putExtra(EXTRA_CMD, cmd)
            }
            return PendingIntent.getBroadcast(
                context, (action + (cmd ?: "")).hashCode(), i,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }

    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        for (id in ids) mgr.updateAppWidget(id, buildViews(context))
        refreshStatusAsync(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH -> refreshStatusAsync(context)
            ACTION_CONTROL -> {
                val cmd = intent.getStringExtra(EXTRA_CMD) ?: return
                controlAsync(context, cmd)
            }
        }
    }

    /** 拉车况并刷新组件文本（goAsync 里跑，避免 ANR） */
    private fun refreshStatusAsync(context: Context) {
        val pending = goAsync()
        Thread {
            try {
                val user = CarControlApplication.getInstance().currentUser
                val views = buildViews(context)
                if (user != null && user.selectedCarId.isNotBlank()) {
                    val r = runBlocking { CarApiClient.getCarStatusRaw(user.token, user.selectedCarId) }
                    val s = r.getOrNull()?.first
                    views.setTextViewText(
                        R.id.widget_status,
                        if (s == null) "读取失败" else
                            (if (s.lockStatus == 1) "已锁" else "未锁") +
                                    " · " + (if (s.windowStatus == "CLOSE") "窗关" else "窗开") +
                                    " · " + s.fuelLeftover + "L / " + s.oilMileage + "km"
                    )
                }
                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, CarWidgetProvider::class.java))
                for (id in ids) mgr.updateAppWidget(id, views)
            } catch (_: Throwable) {
            } finally {
                pending.finish()
            }
        }.start()
    }

    private fun controlAsync(context: Context, cmd: String) {
        val pending = goAsync()
        Thread {
            try {
                val user = CarControlApplication.getInstance().currentUser ?: return@Thread
                val r = runBlocking { CarApiClient.executeCommand(user.token, user.selectedCarId, cmd) }
                val ok = r.getOrNull()?.success == true
                val label = if (cmd == "LockDoor") "闭锁" else "解锁"
                android.os.Handler(context.mainLooper).post {
                    android.widget.Toast.makeText(
                        context, "$label" + (if (ok) "成功" else "失败"), android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (_: Throwable) {
            } finally {
                pending.finish()
                refreshStatusAsync(context)
            }
        }.start()
    }
}
