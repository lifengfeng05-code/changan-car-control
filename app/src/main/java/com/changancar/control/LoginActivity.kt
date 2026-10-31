package com.changancar.control

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ScrollView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.changancar.control.api.CarApiClient
import com.changancar.control.model.LoginResponse
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

class LoginActivity : AppCompatActivity() {
    private lateinit var etPhone: android.widget.EditText
    private lateinit var smsCodeArea: View
    private lateinit var etSmsCode: android.widget.EditText
    private lateinit var btnSendCode: android.widget.Button
    private lateinit var btnLogin: android.widget.Button
    private lateinit var rootScroll: ScrollView
    private lateinit var progressBar: View
    private var countdownJob: Job? = null
    private var canSendCode = true

    companion object {
        /** 发码冷却持久化（服务端限频，重启后也要延续） */
        private const val PREF_SMS = "sms_cooldown"
    }

    override fun onResume() {
        super.onResume()
        restoreCooldown()
    }

    /** 回到前台时按持久化的冷却时间恢复按钮倒计时 */
    private fun restoreCooldown() {
        val phone = runCatching { etPhone.text.toString().trim() }.getOrNull() ?: return
        if (phone.length != 11) return
        val left = remainingCooldown(phone)
        if (left > 0 && countdownJob?.isActive != true) startCountdown(left)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        if (CarControlApplication.getInstance().isLoggedIn()) {
            startMain(); finish(); return
        }

        CrashReporter.showIfAny(this)
        bindViews()
        loadBackground()
        etPhone.addTextChangedListener(watcher { validateInputs() })
        etSmsCode.addTextChangedListener(watcher { validateInputs() })

        btnSendCode.setOnClickListener { onSendCode() }
        btnLogin.setOnClickListener { doLogin() }

        updateSendBtn(true)
        validateInputs()
        restoreCooldown()
    }

    private fun bindViews() {
        etPhone = findViewById(R.id.et_phone)
        smsCodeArea = findViewById(R.id.sms_code_area)
        etSmsCode = findViewById(R.id.et_sms_code)
        btnSendCode = findViewById(R.id.btn_send_code)
        btnLogin = findViewById(R.id.btn_login)
        rootScroll = findViewById(R.id.root_scroll)
        progressBar = findViewById(R.id.progress_bar)
    }

    private fun loadBackground() {
        val path = BgHelper.getLoginBgPath(this)
        BgHelper.applyLoginBg(rootScroll, path)
    }

    private fun watcher(cb: () -> Unit) = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, i: Int, c: Int, a: Int) {}
        override fun onTextChanged(s: CharSequence?, i: Int, b: Int, c: Int) { cb() }
        override fun afterTextChanged(s: Editable?) { cb() }
    }

    private fun showLoading(show: Boolean, disableLogin: Boolean = true) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        btnLogin.isEnabled = !show && disableLogin
        etPhone.isEnabled = !show
        etSmsCode.isEnabled = !show
        btnSendCode.isEnabled = !show
    }
    private fun validateInputs() {
        val p = etPhone.text.toString().trim()
        btnLogin.isEnabled = (p.length == 11 && etSmsCode.text.toString().trim().length >= 4)
    }

    private fun onSendCode() {
        val p = etPhone.text.toString().trim()
        if (p.length != 11) { toast("请输入正确手机号"); return }

        // 客户端限流：服务端对同一号码有频率限制（触发后要等），这里跨重启也要记住
        val left = remainingCooldown(p)
        if (left > 0) {
            toast("请 ${left} 秒后再获取验证码", true)
            startCountdown(left)
            return
        }
        if (!canSendCode) return
        sendSms(p)
    }

    // ---------------- 发码冷却（持久化，按手机号） ----------------

    private fun cooldownPrefs() = getSharedPreferences(PREF_SMS, MODE_PRIVATE)

    private fun cooldownKey(phone: String) = "cooldown_until_$phone"

    private fun remainingCooldown(phone: String): Int {
        val until = cooldownPrefs().getLong(cooldownKey(phone), 0L)
        val left = ((until - System.currentTimeMillis()) / 1000L).toInt()
        return if (left > 0) left else 0
    }

    private fun applyCooldown(phone: String, seconds: Int) {
        val until = System.currentTimeMillis() + seconds * 1000L
        cooldownPrefs().edit().putLong(cooldownKey(phone), until).apply()
        startCountdown(seconds)
    }

    /** 从服务端文案里抠出等待秒数，抠不到按默认值 */
    private fun parseCooldownSeconds(msg: String, fallback: Int = 60): Int {
        val m = Regex("(\\d{1,5})\\s*(秒|s|S)").find(msg)
        if (m != null) return m.groupValues[1].toIntOrNull()?.coerceIn(10, 3600) ?: fallback
        val m2 = Regex("(\\d{1,3})\\s*(分钟|min)").find(msg)
        if (m2 != null) return ((m2.groupValues[1].toIntOrNull() ?: 1) * 60).coerceIn(10, 3600)
        return fallback
    }

    private fun isFrequencyLimited(msg: String): Boolean =
        listOf("频率", "频繁", "过于", "稍后再", "超过", "次数", "限制").any { msg.contains(it) }

    /**
     * 发验证码。官方登录走的是 `/app2/api/user/login/code?mobile=`（不需要图形码）；
     * 只有服务端明确要求图形码时，才回退到带图通道。
     */
    private fun sendSms(phone: String) {
        showLoading(true, false)
        lifecycleScope.launch {
            val r = CarApiClient.sendSmsCode(phone)
            showLoading(false, false)

            if (r.isSuccess) {
                val d = r.getOrNull()
                toast(d?.message?.ifBlank { "验证码已发送" } ?: "验证码已发送")
                applyCooldown(phone, d?.countdown?.coerceAtLeast(30) ?: 60)
                return@launch
            }

            val msg = r.exceptionOrNull()?.message ?: "发送失败"
            when {
                isFrequencyLimited(msg) -> {
                    val wait = parseCooldownSeconds(msg, 60)
                    toast("$msg\n请 $wait 秒后再试", true)
                    applyCooldown(phone, wait)
                }
                // 服务端要求图形码（换绑等场景）→ 回退到带图通道
                msg.contains("图形") || msg.contains("图片") -> openCaptchaFallback(phone)
                else -> toast(msg, true)
            }
        }
    }

    /** 回退：取图形码 → 弹窗 → 带图发码 */
    private fun openCaptchaFallback(phone: String) {
        showLoading(true, false)
        lifecycleScope.launch {
            val captcha = CarApiClient.getImageCode(phone)
            showLoading(false, false)
            if (captcha.isFailure) {
                toast("获取图形验证码失败：" + (captcha.exceptionOrNull()?.message ?: ""), true)
                return@launch
            }
            showCaptchaDialog(phone, captcha.getOrThrow())
        }
    }

    /**
     * 图形验证码弹窗。
     *
     * 关键交互：**确认后不关弹窗**。图形码错时服务端只回「图片校验码设置错误」，
     * 旧写法是关窗再弹新窗（用户看到“又出现新验证码”），现在改成原地清空输入 + 换图 + 行内报错。
     */
    private fun showCaptchaDialog(phone: String, captcha: com.changancar.control.model.CaptchaImage) {
        val density = resources.displayMetrics.density
        val padding = (20 * density).toInt()

        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(padding, (12 * density).toInt(), padding, 0)
        }

        val imageView = android.widget.ImageView(this).apply {
            // 原图只有 86x22，拉伸必糊；按原始像素居中显示，配合 nearest 采样保持锐利
            scaleType = android.widget.ImageView.ScaleType.CENTER
            layoutParams = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setBackgroundColor(0xFFFFFFFF.toInt())
            setPadding((6 * density).toInt(), (6 * density).toInt(), (6 * density).toInt(), (6 * density).toInt())
            isClickable = true
        }

        val tapHint = android.widget.TextView(this).apply {
            text = "看不清？点图片放大（原图 86×22，别拉伸）"
            textSize = 12f
            setTextColor(0xFF8A8A9A.toInt())
            setPadding(0, (6 * density).toInt(), 0, 0)
        }

        val errorText = android.widget.TextView(this).apply {
            textSize = 13f
            setTextColor(0xFFE53935.toInt())
            setPadding(0, (6 * density).toInt(), 0, 0)
        }

        val input = android.widget.EditText(this).apply {
            hint = "输入图中字符"
            inputType = android.text.InputType.TYPE_CLASS_TEXT
            setSingleLine()
        }

        container.addView(imageView)
        container.addView(tapHint)
        container.addView(errorText)
        container.addView(input)

        var current = captcha

        fun paintImage(c: com.changancar.control.model.CaptchaImage) {
            current = c
            val bmp = decodeCaptcha(c.base64)
            imageView.setImageBitmap(bmp)
            // 关键：关掉过滤，像素原样呈现（默认双线性会把 22px 高的字符糊成一团）
            (imageView.drawable as? android.graphics.drawable.BitmapDrawable)?.paint?.isFilterBitmap = false
            input.setText("")
        }

        paintImage(captcha)

        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("图形验证码")
            .setView(container)
            .setPositiveButton("发送验证码", null)
            .setNeutralButton("换一张", null)
            .setNegativeButton("取消", null)
            .create()

        fun refreshImage(onDone: (() -> Unit)? = null) {
            imageView.isEnabled = false
            lifecycleScope.launch {
                val fresh = CarApiClient.getImageCode(phone)
                imageView.isEnabled = true
                if (fresh.isSuccess) {
                    paintImage(fresh.getOrThrow())
                } else {
                    errorText.text = "换图失败：" + (fresh.exceptionOrNull()?.message ?: "")
                }
                onDone?.invoke()
            }
        }

        // 点图放大，便于看清 86x22 的原图
        imageView.setOnClickListener {
            val bitmap = decodeCaptcha(current.base64) ?: return@setOnClickListener
            val factor = 5
            val big = android.graphics.Bitmap.createScaledBitmap(
                bitmap, bitmap.width * factor, bitmap.height * factor, false
            )
            val bigView = android.widget.ImageView(this).apply {
                setImageBitmap(big)
                scaleType = android.widget.ImageView.ScaleType.CENTER
                setBackgroundColor(0xFFFFFFFF.toInt())
                setPadding((8 * density).toInt(), (8 * density).toInt(), (8 * density).toInt(), (8 * density).toInt())
            }
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("图形验证码（放大）")
                .setView(bigView)
                .setPositiveButton("知道了", null)
                .show()
        }

        dialog.setOnShowListener {
            val btnSend = dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEUTRAL)
                .setOnClickListener { errorText.text = ""; refreshImage() }

            btnSend.setOnClickListener {
                val chars = input.text.toString().trim()
                if (chars.isEmpty()) {
                    errorText.text = "请输入图中字符"
                    return@setOnClickListener
                }
                errorText.text = ""
                btnSend.isEnabled = false
                btnSend.text = "发送中…"
                lifecycleScope.launch {
                    val r = CarApiClient.sendSmsCodeWithImage(phone, chars, current.imageId)
                    btnSend.isEnabled = true
                    btnSend.text = "发送验证码"

                    when {
                        r.isSuccess -> {
                            val d = r.getOrNull()
                            dialog.dismiss()
                            toast(d?.message?.ifBlank { "验证码已发送" } ?: "验证码已发送")
                            applyCooldown(phone, d?.countdown?.coerceAtLeast(30) ?: 60)
                        }

                        // 频率限制：关窗 + 冷却，不换图（换图也没用）
                        isFrequencyLimited(r.exceptionOrNull()?.message ?: "") -> {
                            val msg = r.exceptionOrNull()!!.message ?: "发送过于频繁"
                            val wait = parseCooldownSeconds(msg, 60)
                            dialog.dismiss()
                            toast("$msg\n请 $wait 秒后再试", true)
                            applyCooldown(phone, wait)
                        }

                        // 图形码不对 / 过期：原地换一张，保留弹窗
                        (r.exceptionOrNull()?.message ?: "").let { m ->
                            m.contains("图片") || m.contains("校验码")
                        } -> {
                            errorText.text = "图形码不对，已自动换一张，请重输"
                            refreshImage()
                        }

                        else -> errorText.text = r.exceptionOrNull()?.message ?: "发送失败"
                    }
                }
            }
        }
        dialog.show()
    }

    private fun decodeCaptcha(base64: String): android.graphics.Bitmap? = try {
        val raw = base64.substringAfter("base64,", base64)
        val bytes = android.util.Base64.decode(raw, android.util.Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (e: Exception) {
        null
    }

    private fun startCountdown(sec: Int = 60) {
        canSendCode = false
        btnSendCode.isEnabled = false
        countdownJob?.cancel()
        countdownJob = lifecycleScope.launch {
            var r = sec
            while (r > 0 && isActive) {
                btnSendCode.text = "${r}s后重发"
                delay(1000)
                r--
            }
            if (isActive) {
                canSendCode = true
                updateSendBtn(true)
            }
        }
    }

    private fun updateSendBtn(en: Boolean) {
        btnSendCode.isEnabled = en
        btnSendCode.text = if (en) "获取验证码" else "发送中..."
    }

    private fun doLogin() {
        val phone = etPhone.text.toString().trim()
        if (phone.length != 11) return
        showLoading(true)

        val code = etSmsCode.text.toString().trim()
        lifecycleScope.launch {
            try {
                val r = CarApiClient.smsLogin(phone, code)
                if (r.isSuccess) handleOk(r.getOrNull())
                else { showLoading(false); toast(r.exceptionOrNull()?.message ?: "登录失败", true) }
            } catch (e: Exception) { showLoading(false); toast(e.message ?: "登录失败", true) }
        }
    }


    private fun handleOk(resp: LoginResponse?) {
        if (resp == null) { showLoading(false); toast("登录失败", true); return }
        CarControlApplication.getInstance().saveUserInfo(
            com.changancar.control.model.UserInfo(
                token = resp.token, phone = resp.phone, refreshToken = resp.refreshToken,
                loginTime = System.currentTimeMillis(), selectedVin = "", selectedCarId = ""
            )
        )
        toast("登录成功")
        startMain(); finish()
    }

    private fun startMain() {
        startActivity(Intent(this, MainActivity::class.java))
        overridePendingTransition(0x7f010001, 0x7f010002)
    }

    private fun toast(msg: String, long: Boolean = false) {
        Toast.makeText(this, msg, if (long) Toast.LENGTH_LONG else Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() { super.onDestroy(); countdownJob?.cancel() }
}
