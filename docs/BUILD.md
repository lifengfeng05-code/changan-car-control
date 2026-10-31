# 构建记录（v1.3.0-merge）

本机**没有 Android Studio**，工具链是现装的便携版，这里是完整可复现记录。

## 1. 工具链实况

| 组件 | 路径 | 说明 |
| --- | --- | --- |
| JDK 17 | `F:\tools\jdk-17.0.20.1+1` | Temurin 17.0.20.1，清华镜像下载（182 MB，37 MB/s） |
| Android SDK | `F:\android-sdk` | 已含 platforms `android-34`/`android-35`、build-tools `34.0.0`/`35.0.0`/`37.0.0`、platform-tools |
| Gradle | `F:\android-sdk\gradle-8.2\bin\gradle.bat` | 用 SDK 自带的 8.2，**不走 wrapper**（省掉 130 MB 下载） |
| Gradle 缓存 | `F:\tools\gradle-home` | 首次构建自动拉依赖 |

> `local.properties` 原来指向 `E:\android-sdk`（本机已不存在），这是此前一直编译不过的直接原因，现改为 `F:\android-sdk`。

## 2. 为在国内网络下构建所做的改动

1. `settings.gradle.kts`：`pluginManagement` 与 `dependencyResolutionManagement` 都加了阿里云镜像
   （`gradle-plugin` / `google` / `public`）并保留官方源回落。实测阿里云 9–74 ms，`dl.google.com` 6 s 且偶发 TLS 失败。
2. `app/build.gradle.kts`：
   - `org.json:json:20231013` 从 `implementation` 改为 **compileOnly**。Android 运行时自带 `org.json`，
     打成 implementation 会 `checkDebugDuplicateClasses` 失败。
   - 输出目录从写死的 `E:\workspace\changan_reverse\output` 改为项目内 `${rootDir}/output`。
   - `versionCode 10 → 11`，`versionName 1.2.0-v17 → 1.3.0-merge`。
3. 新增根目录 `build.bat`：写好 `JAVA_HOME`/`GRADLE_USER_HOME`/SDK 路径，双击即构建。

## 3. 构建结果

```
BUILD SUCCESSFUL in 1m 34s        # 首次（含依赖下载）
BUILD SUCCESSFUL in 2s            # 增量

package      com.changancar.control
versionCode  11
versionName  1.3.0-merge
label        长安控车
minSdk       26  (Android 8.0)
targetSdk    34
签名         Android Debug（SHA-256 6f4b6147…a2752ccf）
体积         9.9 MB
产物         app/build/outputs/apk/debug/app-debug.apk
             output/app-debug.apk
             ×2 已复制：桌面\转换\ChanganCarControl-1.3.0-merge-debug.apk
```

权限确认（aapt2 dump badging）：`INTERNET`、`ACCESS_NETWORK_STATE`、`BLUETOOTH_CONNECT/SCAN/ADVERTISE`、
`ACCESS_FINE/COARSE_LOCATION`、`FOREGROUND_SERVICE`。

编译期只剩警告，没有错误：`startActivityForResult`/`writeCharacteristic` 等旧 API 弃用提示、
`CryptoUtils` 里被标注废弃的签名方法（预期内）、`probeCbdChannels` 三个参数未使用（保留旧签名）。

## 4. 以后的构建方式

```bat
build.bat           :: debug
build.bat release   :: release（R8 混淆，仍是 debug 签名）
```

或手动：

```bat
set JAVA_HOME=F:\tools\jdk-17.0.20.1+1
set GRADLE_USER_HOME=F:\tools\gradle-home
F:\android-sdk\gradle-8.2\bin\gradle.bat assembleDebug
```

编译前建议先跑静态校验（1 秒，能抓住漏改的引用）：

```bat
python tools\verify_merge.py
```

## 5. 安装与首次使用

两只包（同版本号 `11`、同 debug 签名，可互相覆盖安装）：

| 文件（在 `桌面\转换\`） | 大小 | 说明 |
| --- | --- | --- |
| `ChanganCarControl-1.3.0-merge-release.apk` | 5.56 MB | **推荐先装这个**：R8 混淆 + 资源裁剪 |
| `ChanganCarControl-1.3.0-merge-debug.apk` | 9.9 MB | release 若有异常行为（R8 裁剪导致）换这个，带完整日志 |

工程内产物：`app/build/outputs/apk/{debug,release}/`，同时复制一份到 `output/`。

步骤：

1. 手机开启「允许安装未知来源」，把 APK 传过去安装。
   同签名覆盖安装会保留旧数据；要干净环境先卸载旧版。
   （本机当时没插手机，`adb devices` 为空，所以没有直接 adb 安装。插上后也可以：
   `F:\android-sdk\platform-tools\adb.exe install -r <apk>`）
2. 首次启动 → 短信验证码登录（登录页有「获取验证码」）。
3. 登录后进主界面，**先点右上角齿轮 → 网关环境** 确认为「正式环境 m.iov」。
4. 再点 齿轮 → **接口自检**，会依次跑：token 刷新 → 车辆列表 → 车况，并把车况原始 JSON 打出来。
   任何一步失败，把弹窗内容（点「复制」）发出来即可定位。
5. 车控按钮：设置里的「蓝牙」开关决定走云端还是 BLE；寻车/拍照/泊车会自动走蓝牙或原生页。

> 已在 manifest 打开 `usesCleartextTraffic="true"`：应用内可切到 `http://tspdemo.changan.com.cn`（开发环境），
> 否则 Android 9+ 会直接拦掉明文请求。

## 6. 真机反馈修复记录

### 1.3.1（versionCode 12）：点「获取验证码」报「内部服务器错误」

**根因**：发码接口需要图形验证码，旧实现只传了手机号。

线上实测（`m.iov.changan.com.cn`，用无效号码探测，不会真发短信）：

```
POST /appserver/api/sms/sendVerifyCodeWithImage?mobile=..&deviceId=..&isNev=0
  → {"message":"内部服务器错误","error_id":"9cc15a7f-…"}                        ← 用户看到的就是这个

POST /appserver/api/sms/sendVerifyCodeWithImage?mobile=..&imageCode=abcd&imageId=<真实id>&usage=login
  → {"success":false,"msg":"图片校验码设置错误,请重新设置"}                       ← 参数齐了才进业务校验

POST /appserver/api/sms/getImageCode
  → {"success":true,"code":0,"data":{"id":"f9794d17…","code":"/9j/4AAQSkZJRg…"}}  ← JPEG 的 base64

POST /app2/api/code/cac/sms        → {"code":1,"msg":"token为空"}            ← 登录后才可用（换绑手机号场景）
POST /api/sms/sendAuthcode         → {"code":100510,"msg":"未设置验证手机号"}  ← 同样需要登录态
POST /api/user/mobileLogin         → 内部服务器错误                          ← 不要用
POST /app2/api/user/login/code     → {"code":40000,"msg":"不合法的手机号码"}   ← 短信登录用这个，正常
```

**修复**：

```kotlin
data class CaptchaImage(val imageId: String, val base64: String)
suspend fun getImageCode(mobile: String = ""): Result<CaptchaImage>

// usage 传空会 500；任意非空值都会进入图片校验环节，登录场景用 "login"
suspend fun sendSmsCode(phone: String, imageCode: String, imageId: String, usage: String = "login")
```

`LoginActivity`：点「获取验证码」→ 弹窗显示图形码（点图片刷新）→ 输入字符 → 发码；
服务端若回「图片校验码设置错误」，自动重新拉图再弹，不用手动重开。

**验证**：以上 6 个接口均在真机网络下实测；静态校验通过；两只 APK 已重打包。

### 1.3.2（versionCode 13）：发码提示「短信验证码发送超过频率」

这不是接口错，是**服务端限频**（同一号码短时间多次请求）。之前客户端没有节流：
倒计时只存在内存里，杀进程/退到后台再回来就归零，用户自然会连点。

修复（`LoginActivity`）：

1. 冷却时间**持久化到 SharedPreferences，按手机号分别记**：`cooldown_until_<手机号>`；
   `onResume` / 启动时恢复倒计时，跨重启也拦得住连点。
2. 解析服务端文案里的等待时间：`(\d+)\s*秒`、`(\d+)\s*分钟`，抠不到按 60s。
3. 命中频率限制时**不再自动重弹图形验证码**（原来那会让用户继续撞接口），
   而是进入冷却 + 明确提示「请 N 秒后再试」。
4. 发送成功后按服务端 `countdown`（至少 30s）进冷却。

> 经验值：长安这条通道大约「同号 1 分钟 1 条」，单日还有总量上限。真撞上了只能等，
> 客户端能做的就是别让它发生——现在连续点只会看到倒计时，不会真的再发请求。

### 1.3.3 / 1.3.4（versionCode 14 / 15）：图形验证码「反复弹新图」

用户反馈：填完图形码点登录，又冒出一张新的验证码。

**根因（两个叠加）**

1. **交互错了**：旧实现点「发送验证码」就 `dialog.dismiss()`，失败时再 `showCaptchaDialog()` 弹**新窗+新图**。
   用户看到的就是"又出现一个新的验证码"，而且已经输入的字符全丢。
   服务端图形码错时的文案是 `图片校验码设置错误,请重新设置`，实测（3 次真实取图提交）确认它无法区分
   "字符错" 和 "imageId 未知"，只能重来。
2. **显示糊了**：服务端图形码只有 **86×22 px**（`curl` 取出后 `PIL` 实测），我原先用 `FIT_CENTER` 拉到整宽 ~360dp，
   双线性插值把它糊成一团；我自己放大 10 倍人工识别 3 张都读错，难怪用户输不对。

**修复**

- 弹窗不再关闭：确认按钮原地发码，失败只在弹窗内换图 + 清空输入 + 行内红字提示，**不再弹新窗**。
- 图片按**原始像素**显示（`scaleType=CENTER` + `WRAP_CONTENT`），并关掉 `paint.isFilterBitmap`，
  浏览器级的"像素锐利"效果；点图片弹出 5× nearest 预放大预览。
- 新增「换一张」按钮；图形码错自动换图但保留弹窗。
- 频率限制命中时关窗并进冷却（不再换图，换也没用）。

**未做**：密码登录。`POST /appauth/api/v2/user/sercret-login-solid` 实测对明文/裸参数都返回 500
（`{"status":500,"error":"Internal Server Error","message":"服务内部错误：TODO : m"}`），
说明它要 RSA 密文 + 额外参数，契约没拿到，不硬猜——短信登录是唯一可靠入口。

### 1.4.0（versionCode 16）：收到短信但点登录报「发送频率超过限制」——发码/登录接口用反了

用户反馈：验证码收到了，点登录却提示频率超限。**因为点登录时打的是「发验证码」接口。**

从 cubeScenePro 登录页源码拿到实证（`assets/zhixing/micro.cn.com.uni.cubeScenePro/assets/index-02c436ef.js`）：

```js
// 发验证码（只收 mobile，不需要图形码）
nb = t => J_({ url: "/app2/api/user/login/code", method: "post", params: { mobile: t } })

// 登录（mobile + vercode）
rb = t => J_({ url: "/app2/api/oauth2login/token/stageOne", method: "post", params: t })

// 登录页里就是这么调的
const { code, data: { access_token } } = await X({ mobile: l.value, vercode: o.value })
if (code === 0) s = await Y(access_token)   // 再拿 access_token 换用户信息
```

我上一版把这两个**用反了**：
- 拿 `login/code` 当登录（还多传了个 `vercode`）→ 服务端把它当"再来一条验证码" → 频率限制
- 拿 `sendVerifyCodeWithImage` 当发码 → 多绕了一道图形验证码

线上复测（无效号码探测）：

```
POST /app2/api/user/login/code?mobile=00000000000        → {"code":40000,"msg":"不合法的手机号码"}   ← 发码，只认 mobile
POST /app2/api/oauth2login/token/stageOne?mobile=..&vercode=1234
                                                          → {"code":40305,"msg":"验证码错误，请重试"} ← 登录，认 vercode
POST /app2/api/oauth2login/token/stageOne?mobile=..       → {"code":1,"msg":"存在不能为空的参数"}      ← vercode 必传
GET  /app2/api/v2/user/info?token=fake                    → {"code":40005,"msg":"请求方法不支持：POST"} ← 必须 GET
```

**修复**

- `sendSmsCode(phone)` → `POST /app2/api/user/login/code?mobile=`（无图形码，直接发）
- `smsLogin(phone, vercode)` → `POST /app2/api/oauth2login/token/stageOne?mobile=&vercode=`
  → 拿 `data.access_token` → 再 `GET /app2/api/v2/user/info` 换业务 token（换不到就沿用 access_token）
- 图形验证码通道降级为**回退**：只有服务端回「图形/图片」字样时才弹（`sendSmsCodeWithImage`）

顺带修掉一个自己写出来的编译错：KDoc 里写 `**/app2/...` 时 `**/` 里的 `*/` 提前闭合了注释，
Kotlin 报了一屏 `Expecting member declaration`。

> 注意：`/app2/api/v2/user/info` 这条路径不在自动生成的 378 条清单里（扫描器漏了 URL 拼接写法），
> 已在 `CarApiClient` 里手工登记为 `API_USER_INFO_V2`。

### 真机联调（2026-10-31，Redmi 25102RKBEC / Android 9）

用 USB + adb 在真机上把问题全定位了，这一段是本项目第一次跑通真实链路。

**① 点登录闪退 → 缺 legacy 蓝牙权限**

```
java.lang.RuntimeException: Unable to start activity MainActivity:
java.lang.SecurityException: Need BLUETOOTH permission:
Neither user 10052 nor current process has android.permission.BLUETOOTH.
    at com.changancar.control.MainActivity.onCreate(Unknown Source:595)
```

manifest 只声明了 Android 12+ 的 `BLUETOOTH_CONNECT/SCAN/ADVERTISE`；Android 9/10 上
`getSystemService(BLUETOOTH_SERVICE)` / `adapter` 会直接抛 SecurityException。
修复：补 `BLUETOOTH` + `BLUETOOTH_ADMIN`（`maxSdkVersion=30`），并把 `BleManager.init()`
与 `MainActivity` 里的调用都包进 try/catch（蓝牙坏掉也不影响主界面）。

顺带加了 `CrashReporter`：未捕获异常写 `filesDir/last_crash.txt`，下次启动弹窗可一键复制堆栈
—— 以后没有 adb 也能拿到崩溃信息。

**② 车况拉不到 → `car/data` 必须 POST**

真机实测：

```
GET  /app2/api/car/data?carId=..&keys=*   → {"code":40005,"msg":"请求方法不支持：GET"}
POST /app2/api/car/data?carId=..&keys=*   → 200，返回 170+ 字段
```

`ApiEndpoints.METHODS` 里这条是 `GET,POST`（清单里两种都出现过），生成器取了第一个 → 走了 GET。
已在该调用点显式 `post = true`。

**③ 车况字段重写（真机 + 官方 H5 双证）**

真机返回（节选）：

```json
{"fuelLeftover":45.0,"remainedOilMile":650,"totalOdometer":43533.2,
 "engineStatus":2,"engineSpeed":618,"air":{"temperature":"26","status":"0","wind":"3"},
 "door":0,"window":"0","driverDoor":0,"leftRearDoor":0,"passengerDoor":0,"rightRearDoor":0,
 "diverWindow":0,"leftRearWindow":0,"passengerWindow":0,"rightRearWindow":0,
 "sunroof":0,"trunk":0,"lfTyrePressure":238,"rfTyrePressure":238,"lrTyrePressure":244,"rrTyrePressure":241,
 "lat":30.2288016,"lng":120.380245,"gpsTime":"2026-10-31 08:16:04","vehicleTemperature":34.0,
 "remainingFuel":100,"batteryVoltage":12.1,"keyAlarm":2,"seatHeatingOrVentilation":1,"seriesCode":"C281"}
```

官方 H5 的判定（`assets/DevApp/static/js/chunk-22b36e0e.js`）：

```js
leftLock  = !s.driverDoor      // 车门 0=关 1=开
leftWindow= 1 != s.diverWindow // 车窗（BLE 通道语义：1=关）
trunk     = !s.trunk ; airWindow = !s.sunroof
```

按此重写 `parseCarStatus`：车门/车窗/天窗/后备箱 → 关好判定；`fuelLeftover`→油量、
`remainedOilMile`→续航、`totalOdometer`→总里程、`air.temperature`→车内温度、
`lf|rf|lr|rrTyrePressure`→胎压、`lat/lng`→位置、`gpsTime`→更新时间。
真机界面验证：**剩余燃油 45.0L / 续航 650km / 总里程 43533.2km / 车内温度 26° / 胎压正常**。

**④ 控车：服务端强制 `pinVerifyCode`**

```
POST /app2/api/control/execute?carId=..&cmd=NoSuchCommandXYZ
  → {"code":40005,"msg":"缺少必填参数：pinVerifyCode"}          ← 先校验 PIN，再看 cmd
POST /app2/api/control/check-pin?pin=123456
  → {"code":5,"msg":"请先设置控车码"}                            ← 这台车还没设过控车码
POST /app2/api/control/createPinVerifyCode
  → {"code":0,"data":"2116359125691678720::b6069c3f…"}          ← 已向绑定手机下发设置短信
POST /app2/api/control/set-pin?pin=..&authCode=..
  → {"code":-1000,"msg":"密钥已过期，请重新请求"}                 ← 需要 createPinVerifyCode 的令牌一起提交
```

所以：`pinVerifyCode` 是控车的**第一个必填参数**（不是可选校验）。已实现：
本地记住控车码（`CarApiClient.controlPin`），控车前若没有就弹窗输入一次；
服务端回「控车码 / 密钥」类错误时清掉缓存并提示。

**遗留**：`set-pin` 的令牌参数名未确证（`id::token` 要作为哪个字段提交）。
最快路径是**先在官方 App 设置一次控车码**，再回本 App 填一次即可长期使用。

**⑤ 车辆列表的真实字段**

```
carId 5d0754a5…  vin LS5A2DKE8NA364695  plateNumber 贵A1A2G0
seriesName UNI-V  confName 尊贵型 2022款  isNev 0  pin "empty"
funCode {…}  // 每车能力位：blueKeyControl / control/remoteControl1 / home-newIndex 等页面级开关
```

`funCode` 就是官方 `getCarConfig` 的等价物，已记录，后续可用来做按钮按车裁剪（未接 UI）。

### 控车下发：已排到只剩"原生加密通道"一个变量

把能排除的都排除了（车**在线且运行中**，快照 `gpsTime` 只差 30 秒时测的）：

| 探测 | 结果 | 结论 |
| --- | --- | --- |
| `POST /app2/api/control/check-pin?pin=<明文>` | `code:-1000 密钥已过期` | PIN 不能明文 |
| `POST /app2/api/control/check-pin?pin=<RSA密文>` | `code:0, data:true` | **PIN 校验通过**，加密方式对齐 |
| `POST /app2/api/control/execute` + 密文 PIN（车在线） | `code:10 / 4000 指令发送异常` | 该 HTTP 通道对本车无效 |
| 同上，加 `tuid/vin/deviceType/type/keys`、`senderType`、`mapArgsJson`、JSON body、`vcs-app-id=inCall` | 全部 `4000` | 不是参数缺失 |
| `POST /api/car/controlAuth` | `code:4 越权操作`（共享号）/ `100511 验证码无效`（车主） | 需要短信验证码，非本链路 |
| `POST ostsp…/V2/carControl`（车在线） | `code:3000 服务器内部错误`（含/不含 PIN 都一样） | V2 通道同样需要原生封装 |
| `POST /api/car/secretControl`（AES 自猜 key/iv/参数名 × 12 组） | 一律 500 | 参数名或密钥派生都不对 |
| `GET /app2/api/car/perms` | 共享号缺 `car_control`；车主号无该记录 | 权限不是本车车主号的障碍 |
| `POST /api/car/wakeupTu`（车主+tuid） | `唤醒下发成功`（余 5 次） | 唤醒可用，但 60s 内车未上线（当时车确实睡了） |

**结论**：官方真机分支是
`Plugins.callFunc({Func:"carControl"})` → `navigator.packaging.carControl()` → 原生发 `/api/car/secretControl`，
包体与密钥派生在 `libE5.so` / `libcywall_wrapper.so`（VMP）里。H5 的 `control/execute` 只是**无原生环境的兜底**，
对我们这台车（`deviceType=thu`, `protocolVer=200`）返回 4000。

要打通只剩一条路：**拿到官方 App 那一条真实请求**。
`tools/frida_dump_okhttp.js` 已备好（hook okhttp3.Request$Builder + Cipher 入口，筛 control 相关 URL）：

```bash
# 设备需 root + frida-server
frida -U -f com.changan.uni -l tools/frida_dump_okhttp.js --no-pause
# 然后在官方 App 里点一次「解锁」，日志里会出现 URL / 头部 / 请求体
```

没有 root 的替代：ARM 云真机 / MuMu 12 的 ARM 兼容模式（x86 模拟器跑不了 arm64-only 的加固 App）。

## 7. 已知未完成项（与构建无关）

- 蓝牙钥匙真车握手（需厂商 GD/ST SDK，`BleManager` 帧格式是自造的）；
- 座椅/香氛/UV 等带 `value` 的指令目前只发 `value=1`，档位选择器未做；
- `cmdLogPage` 分页字段名是按命名推断的（`list`/`records` 双兼容）。

### 1.6.x：非控车功能落地（位置 / 报告 / 趋势 / 自检 / 保养）

选「先做非控车功能」后，把逆向清单里能落地的接口全部真机验证并接了 UI
（`MoreActivity`，主界面的「自定义」按钮进入）。

| 功能 | 接口 | 真机验证结果 |
| --- | --- | --- |
| 车辆位置 | `GET /app2/api/car/location` | `萧山区红文路191号2栋 / 杭州市330109 / 30.232733,120.391134 / 0.0km/h / 11:04:48` |
| 用车报告 | `GET /app2/api/car-report/car-report-day?queryDay=yyyyMMdd` | 当天返回 `{}`（**报告要收车后才生成**），自动回退最近 7 天：10-30 有 `评分100 / 里程33km / 油耗7.0 / 时长1.00h` |
| 里程油耗趋势 | `GET /app2/api/car-report/car-energy-trend?queryType=1` | 7 个月：980/720/403/672/605/697/762 km，油耗 6.9→7.0，同车系均值 7.6 |
| 车辆自检 | `POST /appserver/api/carcheck/getCheckResult` | `score 100 / status normal / 正常项10 / 风险项0 / 11:05:21` |
| 保养记录 | `GET /mt/uc/api/maintenance/history` | **需要车主实名账号**：车主 token 有数据（41608km 例行保养、杭州共盛车业），共享/未实名账号回 `车辆信息获取异常` |
| 轨迹开关 | `GET /app2/api/trajectory/status` | `switchStatus:0`（未开启） |
| 轨迹明细 | `/appserver/api/cardata/historyTrackDetail` | 500（参数结构未知，暂缓） |

**踩到的两个坑（已处理）**

1. `car-report-day` 传 `2026-10-30` 会回 `40001 用车报告查询失败`，必须 `20261030`；`car-report-month` 必须 `yyyyMM`。
2. 报告类的 `date` 是"数据日"不是"查询日"：当天报告为空时要回退到前一天，界面里用「数据日期：10-30」标明。

另：`/mt/uc/api/maintenance/history`、控车越权判断都跟**账号身份**强相关——
同一个 App 里换一个未实名/共享账号，接口就从"有数据"变成"拒绝"，这个只能靠账号侧解决，客户端已做明确文案。

### 1.7.x：车辆位置地图（自绘瓦片，免 SDK / 免 Key）

**为什么不用高德/百度 SDK**：两者都要在控制台申请 Key 并绑定包名 + 签名 SHA1，
我们这边无法申请；而且 SDK 会带 20MB+ 的 so，跟"5.8MB 精简"目标冲突。

**做法**：自己写了个 `TileMapView`（约 260 行），直接拼高德栅格瓦片：

```
https://webrd0{1..4}.is.autonavi.com/appmaptile?lang=zh_cn&size=1&scale=1&style=8&x=&y=&z=
```

- Web Mercator 换算 + LruCache + 4 线程下载（https 失败自动降级 http）
- 手势：拖动平移、双击放大、右上角 +/- 按钮
- 坐标：接口返回 WGS-84，高德瓦片是 GCJ-02 → 内置 `wgsToGcj()` 纠偏
  （官方 APK 里的 `libJni_wgs2gcj.so` 就是干这个；不纠偏会偏几百米）
- 「用高德/百度地图打开」按钮：`androidamap://` → `baidumap://` → `uri.amap.com` 三级降级

真机验证：萧山区红文路191号2栋 → 地图上落在 `萧清大道 G104 / 杭申大厦 / 红来草莓采摘园` 一带，
标记点与地址吻合。

**踩到一个很隐蔽的坑（已修，影响面很大）**

瓦片一开始全灰，日志是：

```
W/TileMap: https FAIL SocketException:
  java.security.NoSuchAlgorithmException: Error constructing implementation
  (algorithm: Default, provider: AndroidOpenSSL, class: ...DefaultSSLContextImpl)
E/AndroidRuntime: FATAL EXCEPTION: pool-2-thread-3  java.lang.AssertionError
```

根因不是地图，而是 `CarApiClient` 里从旧代码继承的一行"防御性"操作：

```kotlin
Security.removeProvider("BC"); Security.removeProvider("BouncyCastle")
```

它把 Android 默认 SSLContext（Conscrypt）搞坏了 —— **所有 HttpsURLConnection 都会建连失败**，
而 OkHttp 自带 TLS 栈所以接口一直正常，问题只在瓦片/WebView 下载这类路径暴露。
删掉这两行后一切正常；同时给瓦片线程加了 `catch (Throwable)`，避免线程里的 Error 直接杀进程。

> 教训：全局 `Security.removeProvider(...)` 属于"删了别人轮子"的操作，非必要不要碰。

### 1.8.0：月报 + 里程排名（继续扩非控车数据）

| 卡片 | 接口 | 真机数据 |
| --- | --- | --- |
| 月度用车报告 | `GET /app2/api/car-report/car-report-month?queryMonth=yyyyMM` | 2026-09：评分均值 95 / 最高 100、里程 762km、油耗 7.0、碳减排 15.8kg（优于 0.77%）、超圈层 8 个百分点、最早出行 09-24 05:54 |
| 里程排名 | `GET /app2/api/car-report/mileage-rank-my?month=yyyyMM` | 761.8km → 杭州市第 713 名（超 73%）、浙江省第 4701（超 78%）、全国第 72437（超 67%） |

坑：排名接口的参数名是 `month`，月报是 `queryMonth`，两个都校验严格（缺了直接 40005 说缺哪个）。

### 试过但不做的（都有结论，避免重复踩）

| 功能 | 探测结果 | 结论 |
| --- | --- | --- |
| 远程拍照（触发） | 拍照是控制指令（`CameraIn`/`Panorama` 之类），走那条已确认失效的原生加密通道 | 依赖控车，暂缓 |
| 远程拍照（相册） | `POST /appserver/api/file/getMediaFilesByUserIdAndCarId` **有 10 条记录**（文件名带 `...desensitization.jpg`，size 159B），CDN 返回 `200 + Content-Length: 0` | 账号拿到的是**脱敏空文件**，做相册没意义 |
| 消息中心 | `getUnReadInfoNumber` → `status_code 9999 系统异常`；`getAllLatestInfo`/`pageReceiverInfo` → 500 | 参数结构未知（走的是另一套 Native 消息缓存插件） |
| 电子围栏 | `getFencelist` → `code 3 围栏不存在` | 可建不可查（该车没设围栏），暂不做 |
| 违章查询 | `getCityList` → `code 0 data null`；`getCarWarnByAuth` 需要 cerType/cerCode（实名/授权码） | 需要车主实名 + 授权参数 |
| 车机流量 | `GET /app2/api/mall/digital/balance/app` → 1 条「通用娱乐流量」，`total: 0.0` | 有接口但没额度，做出来是空的 |
| OTA | `getUpgradeInfo` 500、`getLatestOrderHistoryRecord` 缺字段 | 参数结构未知 |
| 安防授权 | `security-guard/get-accredit` → `40008 系统服务异常` | 该车/该账号未开通 |

---

## 🚀 控车打通了（2.0.0）—— 靠一份第三方 HA 集成补齐了最后一块

用户提供 `changan-qiyuan-main`（长安启源的 Home Assistant 集成，真车实测可用），
它的 `api.py` 把官方控车链路的**参数形态**写得很清楚，正好补上我们缺的那一环：

```python
# 实测正确的 payload（缺一个都不行）
carId + cmd + pin=RSA(控车码) + pinVerifyCode=<本次新取的 vc>
# 缺 pin → code:3「输入控车码」；pin 明文 → code:1「解密失败」
# 缺 vc → 40005；vc 复用/过期 → code:10「指令发送异常[4000]」
# 前置：/app2/api/control/auth 认过短信码，否则 1004
```

**我们之前错在哪**：把 RSA 密文塞进了 `pinVerifyCode`，而 `pinVerifyCode` 应该是
`/app2/api/control/createPinVerifyCode?carId=` 现取的**一次性凭证**（形如 `<19位id>::<32位hex>`），
`pin` 才是 RSA 密文。所以每次都 `code:10 / 4000`，看着像"通道死了"，其实是凭证用错。

**修正后的链路（已在 2.0.0 实现并真车验证）**

```
1) POST /app2/api/control/createPinVerifyCode   form{carId}            → vc
2) POST /app2/api/control/execute               form{carId, cmd, pin=RSA(PIN), pinVerifyCode=vc}
3) POST /api/car/getControlInfo                 form{carId, id=taskId} → handleStatus/handleCode
   code:10 → 换新 vc 重试；code:999 → 等 10s 重试；code:1004 → 走短信授权
4) code:1004 时：POST /app2/api/code/cac/sms {mobile, usage:"carControl"}
                 POST /app2/api/control/auth   {carId, authCode}
```

**真车验证（2026-10-31 11:38）**

```
点「解锁」→ createPinVerifyCode 200 → execute 200
  task ..._20261031113829_812 [1] Initialized → [2] Runing → [4] Completed code=0 指令执行成功
  车况回读：driverDoorLock 0 → 1（未锁），gpsTime 11:24 → 11:38:59

点「闭锁」→ task ..._20261031113852_588 Completed code=0
  车况回读：driverDoorLock 1 → 0（已锁），gpsTime 刷新到 11:38:59
```

顺带被这个集成纠正的两个认知：

1. **execute 返回 code:0 只代表"已入队"**，必须轮询 `getControlInfo` 看
   `handleStatus=Completed && handleCode=0` 才算真执行 —— 现在 UI 就是按回执报成败。
2. 车门锁的回读字段是 `leftFrontDoorLock`（0=已锁 / 1=未锁），车窗 `window`（0=关）、
   后备箱 `trunk`（3=已关）；空调真正的开关看 `frontReqWindLevel` 而不是 `airStatus`。

### 2.0.1 / 2.0.2：控车「密钥已过期」与回执判定

**2.0.1 —— 「密钥已过期」= 公钥缓存惹的祸**

`/app2/api/security/key` 下发的 RSA 公钥是**会轮换**的。我为了省一次请求把它缓存了，
公钥一换，服务端就解不开 `pin`，直接回 `-1000 密钥已过期`。
对照 HA 集成：它是**每次控车都现取公钥**（`security_key()` 无缓存）。

改成每次现取 + `-1000` 时换新钥重试一次，PC 与真机复测：

```
GET  /app2/api/security/key            → 260B 公钥
POST /app2/api/control/createPinVerifyCode form{carId} → "2116376656853942272::7f5add78…"
POST /app2/api/control/execute        form{carId, cmd, pin=RSA(172B), pinVerifyCode=vc}
   → {"code":0,"msg":"指令发送成功","data":{"taskId":"…_20261031114810_276","handleStatus":"Initialized"}}
```

**2.0.2 —— RunFailure/1015 不要傻等**

车已处于目标状态时，云端回 `handleStatus=RunFailure, handleCode=1015 车辆当前已处于锁定/解锁车门状态`。
之前轮询会白等 10 次，现在立刻结束，并把 1015 / 文案含「已处于」视为**指令本意已满足**（算成功）。

**最终真机验收（2026-10-31 11:50–11:51）**

```
点「解锁」→ task …_20261031115051_304  Completed code=0 指令执行成功
            车况回读 driverDoorLock 0 → 1（未锁）
点「闭锁」→ task …_20261031115110_744  Completed code=0 指令执行成功
            车况回读 driverDoorLock 1 → 0（已锁）
```

至此：登录、控车、车况、位置、报告、排名、自检、保养 全链路打通，APK 5.86 MB。

### 2.1.x：启动按钮高亮 + 一个「云端报成功但车没执行」的坑

**需求**：车辆处于启动状态时，把「启动」按钮点亮。

实现（`MainActivity.updateUI` → `highlightControlButton`）：
- 运行中：`backgroundTintList` = 主题蓝 `#2F6BFF`，文字白色，图标蓝色（图标压在白圆底上，涂白会看不见）
- 熄火后：`backgroundTintList = null` 并恢复文字/图标颜色
- 真机验证：车在运行中时「启动」呈蓝底白字（见 `re_changan/out/hl_on.png`）

**判据修正**：这台车 `engineStatus` 恒为 `2`（**不是**运行状态位——熄火时也是 2），
只有 `engineSpeed` 能判发动机。改为 `engineSpeed > 50`（停机瞬间会有几十转残留）。

**顺带发现的坑：`CloseEngine` 云端回成功但车端没熄火**

```
POST /app2/api/control/execute  cmd=CloseEngine
  → {"code":0,"msg":"指令发送成功","taskId":"…_20261031115751_419"}
  → getControlInfo: handleStatus=Completed handleCode=0 「指令执行成功」
车况回读：engineSpeed 879 → 819（仍在怠速），gpsTime 刷新
```

也就是说 **`handleCode=0` 只代表"车载网关受理了"**，不代表执行到位。车端可能因为
"人在车内 / 未挂 P 挡 / 钥匙在附近"等安全条件拒绝熄火，但回执照样是成功。
所以 UI 的成败提示要配合车况回读看，这也是为什么高亮逻辑按 `engineSpeed` 而不是按回执来画。

### 2.2.0：背屏 / 小屏支持（小米 17 Pro 妙享背屏）

**先说结论**：小米背屏**没有公开的第三方 SDK**——能上背屏的是系统应用、合作生态和主题。
所以第三方 App 想上背屏只有三条现实路径（本版把能做的两条做了）：

| 路径 | 可行性 | 本版实现 |
| --- | --- | --- |
| 系统小组件（若 HyperOS 背屏支持放小组件） | 依赖机型/系统版本 | ✅ 已做 `CarWidgetProvider` |
| 全屏迷你 Activity（若系统允许把 App 投到背屏 / 外屏运行） | 依赖"外屏运行应用"开关 | ✅ 已做 `BackScreenActivity` |
| ADB/root 指定 display 投屏 | 需 root 或 shell 权限 | 提供命令：`adb shell am start -n com.changancar.control/.BackScreenActivity --display 1` |

**BackScreenActivity**（正方形友好、深色、超大点击区）
- 2×2 四大按钮：闭锁 / 解锁 / 启动-熄火 / 后备箱，按钮中心 44dp 以上
- 顶部一行车况摘要（锁 / 窗 / 尾 / 油量续航）+ 更新时间
- 长按空白刷新；发动机运行中「启动」按钮自动变「熄火」并点亮
- 直接从这里启动时若 `selectedCarId` 为空（主界面才会写），会自己拉一次车列表兜底
- 主题 `AppTheme.BackScreen`：无标题栏、深色状态栏、刘海短边适配

**CarWidgetProvider**（桌面/背屏小组件）
- 2×2 组件：车况摘要 + 闭锁 / 解锁 / 刷新
- 点击直接控车（`goAsync` 里跑，不阻塞主线程），完成后自动刷新摘要
- 点摘要区 → 打开背屏迷你控车页

**验证**：`dumpsys package` 确认 `CarWidgetProvider` 与 `BackScreenActivity` 均已注册；
背屏页在 720×1280 上渲染正常（深色卡片 + 四个大按钮）；
控车链路与主界面共用同一套已真车验证的实现。
