package com.changancar.control

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.changancar.control.api.CarApiClient
import com.changancar.control.api.ControlCommands
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 背屏 / 小屏专用控车页。
 *
 * 背景：小米 17 Pro 的「妙享背屏」没有公开的第三方 SDK，第三方要么做成系统小组件，
 * 要么在支持"外屏运行应用"的机型上直接跑一个 Activity。这个页面按**正方形小屏**设计：
 * 深色、超大点击区、信息极简，横竖屏都能用。
 *
 * 打开方式（任选）：
 *   1. 桌面长按图标 → 快捷方式「背屏控车」（已在 manifest 里声明 shortcut intent）
 *   2. 如果用 ADB / 系统工具能把 Activity 投到背屏 display：
 *        adb shell am start -n com.changancar.control/.BackScreenActivity --display 1
 *   3. 桌面小组件右上角按钮也能进来
 */
class BackScreenActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var tvTime: TextView
    private lateinit var tvEngineLabel: TextView
    private lateinit var btnEngine: View
    private lateinit var btnLock: View
    private lateinit var btnUnlock: View
    private lateinit var btnTrunk: View

    private var carId = ""
    private var token = ""
    private var engineOn = false
    private var busy = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_backscreen)
        window.statusBarColor = 0xFF0B0D12.toInt()
        window.navigationBarColor = 0xFF0B0D12.toInt()

        tvStatus = findViewById(R.id.back_status)
        tvTime = findViewById(R.id.back_time)
        tvEngineLabel = findViewById(R.id.back_engine_label)
        btnEngine = findViewById(R.id.back_engine)
        btnLock = findViewById(R.id.back_lock)
        btnUnlock = findViewById(R.id.back_unlock)
        btnTrunk = findViewById(R.id.back_trunk)

        val user = CarControlApplication.getInstance().currentUser
        if (user == null || user.token.isBlank()) {
            tvStatus.text = "未登录，请先打开主界面登录"
            return
        }
        token = user.token
        carId = user.selectedCarId

        // 直接从这里启动时，selectedCarId 可能还没填（主界面才会写），兜底拉一次车列表
        if (carId.isBlank()) {
            lifecycleScope.launch {
                val r = CarApiClient.getVehicleList(token)
                val first = r.getOrNull()?.firstOrNull()
                if (first == null) {
                    tvStatus.text = "读取车辆失败：" + (r.exceptionOrNull()?.message ?: "账号下无车辆")
                    return@launch
                }
                carId = first.carId
                user.selectedCarId = carId
                CarControlApplication.getInstance().saveUserInfo(user)
                bindClicks()
                refresh()
            }
            tvStatus.text = "读取车辆中…"
            return
        }

        bindClicks()
        refresh()
    }

    private fun bindClicks() {
        btnLock.setOnClickListener { control("LockDoor", "闭锁") }
        btnUnlock.setOnClickListener { control("UnLockDoor", "解锁") }
        btnEngine.setOnClickListener {
            control(if (engineOn) "CloseEngine" else "OpenEngine", if (engineOn) "熄火" else "启动")
        }
        btnTrunk.setOnClickListener { control("OpenTrunk", "开后备箱") }
        findViewById<View>(R.id.back_root).setOnLongClickListener { refresh(); true }
    }

    private fun refresh() {
        lifecycleScope.launch {
            val r = CarApiClient.getCarStatusRaw(token, carId)
            val s = r.getOrNull()?.first
            if (s == null) {
                tvStatus.text = "车况读取失败：" + (r.exceptionOrNull()?.message ?: "")
                return@launch
            }
            engineOn = s.engineOn
            val lockTxt = if (s.lockStatus == 1) "已锁" else "未锁"
            val winTxt = if (s.windowStatus == "CLOSE") "窗关" else "窗开"
            val trunkTxt = if (s.trunkStatus == "CLOSE") "尾关" else "尾开"
            tvStatus.text = "$lockTxt · $winTxt · $trunkTxt · ${s.fuelLeftover}L / ${s.oilMileage}km"
            tvTime.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            // 发动机运行中 → 按钮点亮，文字变「熄火」
            tvEngineLabel.text = if (engineOn) "熄火" else "启动"
            btnEngine.backgroundTintList = android.content.res.ColorStateList.valueOf(
                if (engineOn) 0xFF2F6BFF.toInt() else 0xFF182030.toInt()
            )
        }
    }

    private fun control(cmd: String, label: String) {
        if (busy) return
        busy = true
        tvStatus.text = "正在$label…"
        lifecycleScope.launch {
            try {
                val r = CarApiClient.executeCommand(token, carId, cmd)
                val ctrl = r.getOrNull()
                val ok = ctrl?.success == true
                tvStatus.text = if (ok) "$label 成功" else "$label 失败：" + (ctrl?.message ?: r.exceptionOrNull()?.message ?: "")
            } catch (e: Exception) {
                tvStatus.text = "$label 失败：" + (e.message ?: "")
            } finally {
                busy = false
                lifecycleScope.launch { kotlinx.coroutines.delay(1200); refresh() }
            }
        }
    }
}
