/*
 * frida_dump_okhttp.js —— 抓官方 App 的控车请求（root + frida-server）
 *
 * 为什么这样 hook：
 *   官方 App 的控车在真机分支走 `navigator.packaging.carControl()` → 原生发
 *   `/api/car/secretControl`，请求体在 Java/C 里组包。三条通道都要盖：
 *     1) okhttp3.Request$Builder      —— Java 层 OkHttp（H5 兜底路径）
 *     2) Conscrypt NativeCrypto.SSL_write —— **明文**写入 TLS，能覆盖原生 socket 的 HTTPS
 *     3) javax.crypto.Cipher.doFinal  —— 看 RSA/AES 的算法与入参长度
 *
 * 用法：
 *   frida -U -f com.changan.uni -l frida_dump_okhttp.js --no-pause
 *   # 或者在 App 已经开着时 attach：
 *   frida -U com.changan.uni -l frida_dump_okhttp.js
 *   然后在官方 App 里点一次「解锁」，把日志里 DUMP 段落发出来。
 */

Java.perform(function () {
  var TAG = '[DUMP]';
  var KEYWORD = /carControl|secretControl|control\/execute|wakeupTu|pinVerify|check-pin/i;

  function log(s) { console.log(TAG + ' ' + s); }
  function sep() { console.log(TAG + ' ----------------------------------------------'); }

  /* ---------------- 1) OkHttp ---------------- */
  try {
    var Builder = Java.use('okhttp3.Request$Builder');
    var build = Builder.build;
    Builder.build.overload().implementation = function () {
      var req = build.call(this);
      try {
        var url = req.url().toString();
        if (KEYWORD.test(url)) {
          sep();
          log('OKHTTP ' + req.method() + ' ' + url);
          log('HEADERS ' + req.headers().toString().replace(/\n/g, ' | '));
          var body = req.body();
          if (body) {
            try {
              var Buffer = Java.use('okio.Buffer');
              var buf = Buffer.$new();
              body.writeTo(buf);
              log('BODY ' + buf.readUtf8());
            } catch (e) { log('BODY(unreadable) ' + e); }
          }
        }
      } catch (e) { }
      return req;
    };
    log('okhttp3.Request$Builder hooked');
  } catch (e) {
    log('okhttp hook skipped: ' + e);
  }

  /* ---------------- 2) Conscrypt：明文 TLS 写入 ---------------- */
  try {
    var NC = Java.use('com.android.org.conscrypt.NativeCrypto');
    var sslWrite = NC.SSL_write.overload('long', '[B', 'int', 'int');
    sslWrite.implementation = function (ssl, buf, offset, len) {
      try {
        var bytes = Java.array('byte', buf);
        var take = Math.min(len, 8192);
        var s = '';
        for (var i = offset; i < offset + take; i++) s += String.fromCharCode(bytes[i] & 0xff);
        // 只保留像 HTTP 请求头/JSON 的内容
        if (/^(GET|POST|PUT|DELETE) |"carId"|pinVerifyCode|secretControl/.test(s)) {
          sep();
          log('TLS_PLAINTEXT (' + len + 'B)');
          log(decodeURIComponent(escape(s)).substring(0, 2500));
        }
      } catch (e) { }
      return sslWrite.call(this, ssl, buf, offset, len);
    };
    log('Conscrypt NativeCrypto.SSL_write hooked');
  } catch (e) {
    log('conscrypt hook skipped: ' + e);
  }

  /* ---------------- 3) 加密算法调用 ---------------- */
  try {
    var Cipher = Java.use('javax.crypto.Cipher');
    var doFinal = Cipher.doFinal.overload('[B');
    doFinal.implementation = function (input) {
      var out = doFinal.call(this, input);
      try {
        var alg = this.getAlgorithm();
        if (/AES|RSA/i.test(alg)) {
          var inLen = input ? input.length : 0;
          log('CIPHER ' + alg + '  in=' + inLen + 'B out=' + (out ? out.length : 0) + 'B');
        }
      } catch (e) { }
      return out;
    };
    log('javax.crypto.Cipher hooked');
  } catch (e) {
    log('cipher hook skipped: ' + e);
  }

  log('ready —— 现在去官方 App 点一次「解锁」');
});
