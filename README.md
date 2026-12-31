# 长安汽车远程控车 App (ChanganCarControl)

原生 Kotlin 控车客户端，协议来自对官方 APK（`base..apk`，273 MB）的逆向。

> **v1.1 协议修正版**：本次把逆向确证结果合并进来，修掉了 4 处错误协议与 8 个未定义常量
> （此前源码编译不过，仓库里的 `app-debug.apk` 是改动前的历史产物）。
> 逐条对照见 **[docs/MERGE.md](docs/MERGE.md)**；逆向全文见 **[docs/REPORT.md](docs/REPORT.md)**。
> 另一客户端变体（`io.github.aw1y2z.changan` 1.1.5，`inCall` + VCS-HMAC 签名 + openc 网关）的
> MQTT / 数字钥匙 / native 常量表详见 **[docs/NATIVE-CLIENT.md](docs/NATIVE-CLIENT.md)**。

## 核心特性

- **轻量**：目标 < 10 MB（原 APK 273 MB）
- **原生**：Kotlin + AndroidX，无 uni-app / Cordova
- **背屏适配**：深色主题、大按钮、高对比度（小米 17 Pro 背屏）
- **功能**：门锁 / 引擎 / 车窗 / 天窗 / 后备箱 / 氛围与座椅 / 寻车 / 车况 / 蓝牙钥匙
- **协议**：与官方 App 同一套网关、参数约定与错误码（**无签名**，见下）

---

## 界面预览

| 主页（上半屏） | 主页（下半屏） |
| --- | --- |
| ![主页](docs/screenshots/main-home.png) | ![主页下半屏](docs/screenshots/main-lower.png) |

截图中的里程、油量、时间和位置均为虚构示例，运行时数据来自云端车况接口。

---

## 协议要点（以还原出的 `axios/http.js` 为准）

| 项 | 值 |
| --- | --- |
| 正式网关 | `https://m.iov.changan.com.cn` |
| 其他环境 | `dev`=tspdemo / `pre`=pre-m / `test`=test-m / 腾讯云=cloud.incallapi（应用内可切换） |
| 特殊网关 | `/driverCenter/`、`/openService/` 前缀 → `https://ostsp.changan.com.cn` |
| 请求头 | `vcs-app-id: uni`、`X-VCS-User-Token: <token>`（**没有 sign / appid / appSecret**） |
| 参数位置 | `token` / `deviceId` / `isNev` / `client_id` 与业务参数**全在 query**；POST body 常为空 |
| token 续期 | `GET /cac/api/v1/oauth2/refresh_token?client_id=bce34639784c4b159e7ebeda9a5d13bb&refresh_token=..` |
| 登录加密 | RSA/ECB/**PKCS1Padding**（等价 jsencrypt），公钥来自 `GET /app2/api/security/key` |
| 数组参数 | `arrayFormat=repeat`（`a=1&a=2`） |

响应码：`0` 成功；`success=false` 且 `code∈{2,46000}` → 刷新 token 后重放；`1005` 单点登录踢线；
`-1000` 静默；`1314` 强提示。

### 云端指令（20 条，大小写敏感）

```
LockDoor / UnLockDoor          OpenEngine / CloseEngine
OpenWindow / CloseWindow / WindowSlit
OpenDormer / CloseDormer / SkyWindowLiftUp
OpenTrunk / CloseTrunk         SeatHeating / SteeringWheelHeating
OpenFragrance / CloseFragrance
openUltraVioletLight / closeUltraVioletLight
unlockChargingGun              musicLightShow
```

开关同指令的能力（座椅/方向盘加热/香氛/杀菌/灯光秀）靠 `value` 区分档位。
寻车、闪灯、拍照、遥控泊车**不在**云端指令表里 —— 走蓝牙或原生页面，代码里由
`ControlCommands.resolve(...).channel` 自动分流。

### 控车链路

```
POST /app2/api/control/execute?carId=..&cmd=..[&pinVerifyCode=..]
        → data.taskId
POST /api/car/getControlInfoByTaskId?carId=..&taskId=..   （≈900ms × 12 次）
        → status/finish → SUCCESS | FAILED | TIMEOUT
车况：POST /app2/api/car/data?carId=..&keys=*
```

PIN：需要时先 `POST /app2/api/control/check-pin?carId=..&pin=..`，通过后再带 PIN 下发。

---

## 工程结构

```
ChanganCarControl_build2/
├── app/src/main/java/com/changancar/control/
│   ├── api/
│   │   ├── EnvConfig.kt          5 套网关环境 / baseUrl 覆盖 / vcs-app-id / isNev
│   │   ├── ApiEndpoints.kt       378 条接口常量，75 个分组（自动生成）
│   │   ├── ApiCode.kt            响应码语义 + ApiException + Envelope
│   │   ├── ControlCommands.kt    真指令表（cmd / label / 能力组 / 通道 / 档位）
│   │   └── CarApiClient.kt       网关客户端（拦截器语义复刻）
│   ├── ble/BleManager.kt         BLE 车控（帧格式待按厂商 SDK 校准）
│   ├── model/Models.kt           数据模型（含 ControlCommand 旧枚举，保持兼容）
│   ├── MainActivity.kt           主控界面 / 环境切换 / 接口自检
│   ├── LoginActivity.kt          短信登录
│   ├── CarStatusActivity.kt      车况详情
│   ├── CarLocationActivity.kt    车辆位置
│   ├── CarCameraActivity.kt      远程拍照
│   ├── BgHelper.kt               背屏/背景
│   └── CarControlApplication.kt  全局状态
├── app/src/main/assets/api_catalog.json    接口清单（排障用）
├── docs/
│   ├── MERGE.md      本次合并：协议修正表、新增/改动文件、验证状态
│   ├── REPORT.md     逆向分析报告（技术栈、加固、模块地图）
│   ├── API.md        378 条接口目录
│   ├── PROTOCOL.md   车控协议（指令/字段/双通道/轮询/PIN）
│   └── BRIDGE.md     原 App 54 个 Cordova 插件 → 能力映射
└── tools/
    ├── api_inventory.json          接口扫描结果（生成器输入）
    ├── control_config.json         原 APK 的 38 条按钮定义
    ├── gen_kotlin_endpoints.py     生成 ApiEndpoints.kt + api_catalog.json
    └── verify_merge.py             静态校验（无 JDK 时的替代验证）
```

## 构建

本机**没有 Android Studio**，用的是便携工具链（已装好）：

| 组件 | 说明 |
| --- | --- |
| JDK 17 | 设 `JAVA_HOME` |
| Android SDK | platform 34、build-tools 34，路径写进 `local.properties`（已在 `.gitignore`） |
| Gradle | 用仓库自带 `gradlew.bat` |

```bat
build.bat              :: 出 debug APK
build.bat release      :: 出 release APK（R8 混淆）
```

手动：

```bat
set JAVA_HOME=<JDK 17 路径>
.\gradlew.bat assembleDebug
.\gradlew.bat assembleRelease   :: R8 混淆，产物在 app\build\outputs\apk\release\
```

编译前可先跑静态校验（秒级定位漏改引用）：`python tools\verify_merge.py`

当前版本 **v2.2.0-backscreen**（`com.changancar.control` versionCode 35，release APK 约 5.6 MB，主界面已重做为卡片式布局），
详见 **[docs/BUILD.md](docs/BUILD.md)**。`settings.gradle.kts` 已配阿里云镜像，
`org.json` 改为 `compileOnly`（Android 自带，避免 duplicate class）。

## 发布产物

| 项 | 值 |
| --- | --- |
| 文件 | [`release/app-release.apk`](release/app-release.apk) |
| 版本 | versionName `2.2.0-backscreen` / versionCode 35 |
| 体积 | 5.6 MB（5888455 字节） |
| SHA-256 | `C2958590EAD7DD88377069DEB557BE039987CC4B22BFB4900D9E7F6919AA7DA1` |

安装到已连接 ADB 的手机：

```bat
adb install -r release\app-release.apk
```

release 包沿用 Android 调试签名（`signingConfig = signingConfigs.getByName("debug")`），只适合自用安装；仓库不含签名证书与密码。

## 排障

应用内：设置（齿轮）→ **网关环境**（切环境）/ **接口自检**（自动跑 token 刷新 → 车列表 → 车况，
失败点直接列出来，可一键复制）。

抓包日志：所有响应写入 `cacheDir`（`CarApiClient.debugDir`），文件名即接口路径。

## 已验证 / 未验证

- 已验证（静态）：`tools/verify_merge.py` —— 25 处接口常量引用均存在、`CarApiClient` 58 个公开成员与
  UI 调用一致、15 个 .kt 括号配平、`ControlCommand` 18 条枚举全部有映射、无未定义 `API_*`。
- 未验证：真实编译打包、真车响应结构（车况字段已按真/旧两套命名兼容；`cmdLogPage` 分页字段为推断）。

## 与官方 APK 的差异

| 项 | 官方 APK | 本 App |
| --- | --- | --- |
| 体积 | 273 MB | 目标 < 10 MB |
| 框架 | Cordova + 34 个 Vue3 微应用 | 原生 Kotlin |
| 功能 | 全量（商城/社区/维保/OTA…） | 仅控车核心 |
| 加固 | 爱加密 + cywall VMP | 无（保留 R8 混淆） |
| 蓝牙钥匙 | 原生 BlueKeyPlugin2 + 安全芯片 | 接口预留（需厂商 SDK） |

## 说明

仅供个人车辆自用与研究。长安汽车及相关商标归其权利人所有。

仓库已做脱敏处理：文档与注释里的 VIN、车牌、carId、经纬度、里程、接口令牌等均替换为占位符或虚构示例，`CryptoUtils` 中历史遗留的 appId/appSecret 与示例 VIN 已删除，未包含任何签名证书、登录账号或密码。代码里保留的固定串只有官方 App 公开调用串里的 OAuth `client_id`，它是 token 刷新接口的必传参数。
