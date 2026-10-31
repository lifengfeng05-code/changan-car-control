package com.changancar.control.utils

import java.security.KeyFactory
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.spec.X509EncodedKeySpec
import java.util.*
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * 加密工具类。
 *
 * 逆向结论（以官方 APK 内还原出的 `axios/http.js` 为准）：
 *
 *  - 当前版本的车联网网关**不使用签名**。请求头只有 `vcs-app-id`，鉴权靠 query/header 里的 `token`。
 *    下面的 [generateSign] / [getRequestHeaders] 属于旧版/其它产品线残留，**不要**再往请求里塞 sign，
 *    否则会被网关判为非法参数。
 *  - 真正用到的加密只有一处：登录/敏感字段的 RSA 加密。
 *    官方用 jsencrypt 的 `encrypt()`，即 **RSA/ECB/PKCS1Padding**，不是 OAEP。
 *    公钥由 `GET /app2/api/security/key` 动态下发（base64，无 PEM 头尾）。
 */
object CryptoUtils {

    /** @deprecated 网关已不使用签名，保留仅为兼容旧代码 */
    @Deprecated("网关不使用签名，见本文件头注释", level = DeprecationLevel.WARNING)
    private const val APP_ID = "0a7058f2fcd72ee8f98c7847085b6307"

    /** @deprecated 同上 */
    @Deprecated("网关不使用签名，见本文件头注释", level = DeprecationLevel.WARNING)
    private const val APP_SECRET = "AFB17D724B5EC7CDC2142D2F012B9B44"

    private const val NONCE_CHARS = "ABCDEFGHJKMNPQRSTWXYZabcdefhijkmnprstwxyz23456789"

    // ================================================================
    // RSA/PKCS1Padding —— 与官方 jsencrypt.encrypt 等价（登录密码用这个）
    // ================================================================

    /**
     * RSA/ECB/PKCS1Padding 加密，返回 Base64。
     * @param plaintext 明文（密码/PIN）
     * @param publicKeyPEM 服务端下发的 PEM 公钥
     */
    fun encryptRsaPkcs1(plaintext: String, publicKeyPEM: String): String {
        val key = parsePublicKey(publicKeyPEM)
        val cipher = try {
            Cipher.getInstance("RSA/ECB/PKCS1Padding", "AndroidOpenSSL")
        } catch (_: Exception) {
            Cipher.getInstance("RSA/ECB/PKCS1Padding")
        }
        cipher.init(Cipher.ENCRYPT_MODE, key)
        return Base64.getEncoder().encodeToString(cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8)))
    }

    private fun parsePublicKey(publicKeyPEM: String): java.security.PublicKey {
        var keyBody = publicKeyPEM
            .replace("-----BEGIN PUBLIC KEY-----", "")
            .replace("-----END PUBLIC KEY-----", "")
            .replace("-----BEGIN RSA PUBLIC KEY-----", "")
            .replace("-----END RSA PUBLIC KEY-----", "")
            .replace("\n", "").replace("\r", "").replace(" ", "").trim()
        keyBody = when (keyBody.length % 4) {
            2 -> "$keyBody=="
            3 -> "$keyBody="
            else -> keyBody
        }
        val keyBytes = Base64.getDecoder().decode(keyBody)
        val keyFactory = try {
            KeyFactory.getInstance("RSA", "AndroidOpenSSL")
        } catch (_: Exception) {
            KeyFactory.getInstance("RSA")
        }
        return keyFactory.generatePublic(X509EncodedKeySpec(keyBytes))
    }

    // ================================================================
    // RSA-OAEP-256（旧实现，仅在服务端明确要求 OAEP 时使用）
    // ================================================================

    /**
     * 用服务端RSA公钥（PEM格式）对明文做OAEP-SHA256加密，返回Base64密文
     * @param plaintext 明文（用户输入的PIN）
     * @param publicKeyPEM PEM格式公钥（含-----BEGIN/END-----）
     * @return Base64编码的密文
     */
    fun encryptRSAOAEP256(plaintext: String, publicKeyPEM: String): String {
        val publicKey = parsePublicKey(publicKeyPEM)
        val cipher = try {
            Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding", "AndroidOpenSSL")
        } catch (_: Exception) {
            Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding")
        }
        cipher.init(Cipher.ENCRYPT_MODE, publicKey)
        return Base64.getEncoder().encodeToString(cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8)))
    }

    // ================================================================
    // 签名相关
    // ================================================================

    /**
     * 生成请求签名
     *
     * @deprecated 网关不使用签名（见文件头注释）。当前版本请求头只需 `vcs-app-id`
     *             与 `token`，加 sign 反而可能被判非法参数。
     */
    @Deprecated("网关不使用签名，改用 vcs-app-id + token", level = DeprecationLevel.WARNING)
    fun generateSign(params: Map<String, Any?>, clientId: String): String {
        // 1. 参数排序
        val sortedParams = params
            .filter { it.value != null }
            .toSortedMap()
            .map { "${it.key}=${it.value}" }
            .joinToString("&")
        
        // 2. 时间戳和随机数
        val timestamp = System.currentTimeMillis()
        val nonce = generateNonce(6)
        
        // 3. 拼接待签名字符串
        val signString = StringBuilder().apply {
            append("appId=").append(APP_ID).append("&")
            append("clientId=").append(clientId).append("&")
            append("nonce=").append(nonce).append("&")
            append("timestamp=").append(timestamp).append("&")
            append(sortedParams)
            append("appSecret=").append(APP_SECRET)
        }.toString()
        
        // 4. SHA256 + 大写
        return sha256(signString).uppercase(Locale.getDefault())
    }

    /**
     * 生成请求头参数
     *
     * @deprecated 带 sign/appid 的头是旧版协议；现网只需 `vcs-app-id` + `X-VCS-User-Token`。
     *             实际实现见 [com.changancar.control.api.CarApiClient]。
     */
    @Deprecated("改用 CarApiClient 的 vcs-app-id + token 头", level = DeprecationLevel.WARNING)
    fun getRequestHeaders(vin: String?, token: String?): Map<String, String> {
        val clientId = vin ?: "LS4ASE2E5NB352136"
        val timestamp = System.currentTimeMillis().toString()
        val nonce = generateNonce(6)
        
        return mapOf(
            "timestamp" to timestamp,
            "nonce" to nonce,
            "appid" to APP_ID,
            "clientId" to clientId,
            "sign" to generateSign(emptyMap(), clientId),
            "X-VCS-User-Token" to (token ?: ""),
            "vcs-app-id" to "inCall",
            "Content-Type" to "application/json",
            "Accept" to "application/json"
        )
    }

    /**
     * SHA256哈希
     */
    fun sha256(input: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val hash = digest.digest(input.toByteArray(Charsets.UTF_8))
            hash.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            ""
        }
    }

    /**
     * 生成随机字符串（用于nonce）
     */
    fun generateNonce(length: Int = 6): String {
        val random = Random()
        return (1..length)
            .map { NONCE_CHARS[random.nextInt(NONCE_CHARS.length)] }
            .joinToString("")
    }

    /**
     * 获取当前时间戳（毫秒）
     */
    fun getTimeStamp(): Long = System.currentTimeMillis()

    /**
     * 验证签名（服务端返回时验证用）
     */
    fun verifySign(params: Map<String, String>, sign: String, clientId: String): Boolean {
        return generateSign(params.mapValues { it.value as Any? }, clientId) == sign.uppercase()
    }

    // ================================================================
    // AES/CBC/PKCS7Padding 加密 — 用于控制payload加密（对齐智能小安）
    // ================================================================

    /**
     * AES/CBC/PKCS7Padding 加密
     * @param plaintext 明文
     * @param key 16/24/32 字节密钥
     * @param iv 16 字节 IV
     * @return Base64编码的密文
     */
    fun encryptAES(plaintext: String, key: ByteArray, iv: ByteArray): String {
        val cipher = Cipher.getInstance("AES/CBC/PKCS7Padding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), IvParameterSpec(iv))
        val encrypted = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        return Base64.getEncoder().encodeToString(encrypted)
    }

    /**
     * AES/CBC/PKCS7Padding 解密
     * @param ciphertext Base64编码的密文
     * @param key 16/24/32 字节密钥
     * @param iv 16 字节 IV
     * @return 明文字符串
     */
    fun decryptAES(ciphertext: String, key: ByteArray, iv: ByteArray): String {
        val cipher = Cipher.getInstance("AES/CBC/PKCS7Padding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), IvParameterSpec(iv))
        val decrypted = cipher.doFinal(Base64.getDecoder().decode(ciphertext))
        return String(decrypted, Charsets.UTF_8)
    }

    /**
     * 登录请求体 RSA 加密（对齐智能小安 OFFICIAL_STAGE_ONE_URL 请求）
     * 将手机号 + 短信验证码用 RSA 公钥加密后发送
     * @param phone 手机号
     * @param smsCode 短信验证码
     * @param publicKeyPEM 从 /app2/api/v2/security/key 获取的 PEM 公钥
     * @return Base64编码的加密请求体（JSON字符串加密结果）
     */
    fun encryptLoginPayload(phone: String, smsCode: String, publicKeyPEM: String, clientId: String): String {
        val payload = """{"phone":"$phone","vercode":"$smsCode","client_id":"$clientId"}"""
        return encryptRSAOAEP256(payload, publicKeyPEM)
    }

    /**
     * 从 Token 派生 AES 密钥（占位函数）
     * 
     * TODO: 需通过 Frida 动态分析 libcloud_secure.so 中的 nativeBuildAccessTokenKey()
     *       确认实际的密钥派生逻辑（目前推测为 SHA256(token) 取前16字节作为 AES-128 密钥）。
     *       在动态分析确认之前，直接调用此函数将返回全零占位密钥并抛日志警告。
     * 
     * @param token OAuth2 access_token
     * @return 16 字节 AES 密钥（占位值）
     */
    fun deriveAESKey(token: String): ByteArray {
        android.util.Log.w("CryptoUtils", "deriveAESKey: TODO — 需Frida动态分析libcloud_secure.so确认派生逻辑。当前返回占位密钥。")
        // 占位: SHA256(token) 取前16字节（待动态分析确认）
        val digest = MessageDigest.getInstance("SHA-256").digest(token.toByteArray(Charsets.UTF_8))
        return digest.copyOf(16)
    }

    /**
     * 生成随机 AES IV（16 字节）
     */
    fun generateRandomIV(): ByteArray {
        val iv = ByteArray(16)
        SecureRandom().nextBytes(iv)
        return iv
    }

    /**
     * 以 Base64 编码的 IV 格式（方便传输）
     */
    fun generateRandomIVBase64(): String {
        return Base64.getEncoder().encodeToString(generateRandomIV())
    }

}
