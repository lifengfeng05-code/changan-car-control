# 抓官方 App 的控车请求（root + frida）

目标：拿到官方 App 点击「解锁」时那一条真实请求（URL / 头 / 请求体 / 加密方式），
然后在我们的精简 App 里 1:1 复刻。这是打通控车的**唯一**剩余障碍。

我们已经确认的事实（不用再试）：

| 通道 | 结果（车在线时同样） |
| --- | --- |
| `POST /app2/api/control/execute` | `{"code":10,"msg":"指令发送异常，请重试[4000]!"}` |
| `POST ostsp…/V2/carControl` | `{"code":3000,"msg":"服务器内部错误"}` |
| `POST /api/car/secretControl`（明文/自猜 AES） | 500 |
| `POST /app2/api/control/check-pin` + **RSA 密文** PIN | `{"code":0,"data":true}` ← 这条是通的 |
| `POST /api/car/wakeupTu`（车主 + tuid） | `唤醒下发成功`（余 5 次） |

所以官方一定还有我们没看到的东西 → 抓它。

---

## 一、准备（10 分钟）

1. **电脑**：已装 `adb`（`F:\android-sdk\platform-tools`）、Python；
   ```bat
   pip install frida-tools
   ```
2. **手机**：解锁并 root（Magisk），装 Magisk App，把 `su` 授权给 adb shell。
3. **下载 frida-server**：与手机架构一致的那个
   - 小米/红米/大多数手机 → `frida-server-16.x.x-android-arm64.xz`
   - 查看架构：`adb shell getprop ro.product.cpu.abi`（`arm64-v8a` 就用 arm64）
   - 解压后重命名成 `frida-server`，放到 `F:\ChanganCarControl_build2\tools\`
4. 确认 frida 版本和 frida-server 版本一致（版本不一致连不上）。

## 二、一键跑起来

```bat
cd F:\ChanganCarControl_build2\tools
push_frida.bat com.changan.uni
```

脚本会：检查 root → 推 `frida-server` 到 `/data/local/tmp` 并后台启动 → 校验连接 →
把 `frida_dump_okhttp.js` 推上去 → `frida -U -f com.changan.uni -l dump.js --no-pause`。

> 官方 App 的包名可能是 `com.changan.uni`（模拟器上是这个）；真机上用
> `adb shell pm list packages | findstr changan` 确认。

## 三、点一次「解锁」，把日志发我

脚本挂了三层 hook，只会打印含 `carControl / secretControl / control/execute / pinVerify / wakeupTu` 的流量：

```
[DUMP] ----------------------------------------------
[DUMP] OKHTTP POST https://m.iov.changan.com.cn/api/car/secretControl?...
[DUMP] HEADERS vcs-app-id: uni | X-VCS-User-Token: <token> | Content-Type: application/json
[DUMP] BODY {"carId":"<carId>","cmd":"UnLockDoor","pinVerifyCode":"...","sign":"..."}
[DUMP] CIPHER AES/CBC/PKCS5Padding  in=128B out=160B
[DUMP] TLS_PLAINTEXT (512B)
[DUMP] POST /api/car/secretControl HTTP/1.1 ...
```

只要出现这一段，我就能：
1. 看清真实端点、必需参数、是否有 `sign`/`keyId`/`encKey`
2. 从 `CIPHER` 行判断 AEMS/RSA 的参数与密钥长度
3. 复刻到我们的 App 里，控车就能通

**请把从 `[DUMP] ------` 开始到下一个 `[DUMP] ------` 之间的全部内容发出来**（敏感信息可以只留结构，把 token 中间打码）。

## 四、常见问题

| 现象 | 处理 |
| --- | --- |
| `frida-ps -U` 报 `unable to connect` | frida-server 没起来或版本不匹配；`adb shell "su -c '/data/local/tmp/frida-server'"` 手动前台跑看报错 |
| App 启动就闪退 | 加固 App 检测到注入。先 `-f` 冷启动挂载（脚本就是这么干），不要 attach 已在跑的进程；仍不行用 `--enable-jit` 或换 frida 15.x |
| 只看到 `CIPHER` 没有 `TLS_PLAINTEXT` | 说明原生层自己做了 TLS（BoringSSL 内联），把 `libconceal.so`/`libcywall_wrapper.so` 里的 `SSL_write` 也 hook（在脚本里加 `Module.findExportByName(null, 'SSL_write')`） |
| 官方 App 在这台设备上跑不起来 | 官方 App 只有 `arm64-v8a`，x86 模拟器（LDPlayer/雷电）跑不了；必须真机或 ARM 云手机 |

## 五、抓不到时的替代方案

1. **ARM 云手机**（红手指 / 阿里云无影）：云机一般自带 root，装官方 App + 同样跑 frida 脚本。
2. **mitmproxy + Magisk 证书模块**：需要 root 装系统证书；
   ```bash
   # PC 上
   mitmproxy -p 8888
   # 手机连同一 WiFi，设置代理 192.168.x.x:8888，装 mitm.it 的 CA 到系统证书区
   ```
   官方 App 若开了证书固定（pinning）会失败，那就还是回到 frida（hook `TrustManager` / `CertificatePinner`）。
3. **退一步：不抓包也能做的**（如果你不想 root）：
   - 我们 App 现在这个 4000 会一直存在，控车只能靠官方 App
   - 我可以继续把非控车功能做满（消息中心参数、轨迹回放、深色主题/背屏适配、多车管理）

---

抓包结果发我之后，预计 1 小时内能把控车打通（加密逻辑已经定位到 RSA + 原生 AES 两段）。