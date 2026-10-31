# 合并说明：把逆向结果灌进 ChanganCarControl

本次把 APK 逆向（`docs/REPORT.md`）的**确证结论**合进了这个原生工程。
核心变化：**修掉了 4 处错误协议 + 8 个未定义常量（原项目根本编译不过）+ 补上 378 条接口常量与真指令表**。

---

## 1. 原项目编译失败的直接原因

`CarApiClient.kt` 引用了 8 个从未定义的常量：

```
API_SECURITY_KEY / API_FLOW_BALANCE / API_PIN_VERIFY_CREATE / API_PIN_VERIFY_CODE
API_CONTROL_HISTORY / API_MEDIA_FILES / API_BASE / API_URL
```

`app/build/outputs/apk/debug/app-debug.apk`（10 MB）是这些改动之前的历史产物，
之后的源码一直没再编译成功 —— 这就是 build_log 攒了十几个的原因。

**处理**：整个网络层重写，路径不再手写字符串，全部改成 `ApiEndpoints.*` 常量（自动生成，见第 3 节）。

---

## 2. 协议修正表（错的 → 对的）

| 位置 | 原实现（错） | 现实现（源码确证） |
| --- | --- | --- |
| 车辆列表 | `GET /app2/api/user/cars` | `GET /app2/api/v3/user/cars-by-brand-codes?brandCodes=CHANGAN,CaNewEnergy,CHANGAN_EV` |
| 任务轮询 | `GET /app2/api/control/task-result?taskId=` | `POST /api/car/getControlInfoByTaskId?carId=..&taskId=..` |
| token 续期 | `GET https://incallapi.../cac/api/v1/oauth2/refresh?type=0` | `GET /cac/api/v1/oauth2/refresh_token?client_id=bce34639784c4b159e7ebeda9a5d13bb&refresh_token=..`（走 m.iov） |
| 登录加密 | RSA-**OAEP**-256 | RSA/**ECB/PKCS1Padding**（等价官方 jsencrypt.encrypt） |
| 请求签名 | `sign = SHA256(appId+clientId+nonce+timestamp+sortedParams+appSecret)` + `appid/sign` 头 | **不用签名**。该版本只带 `vcs-app-id` 头 + query 里的 `token` |
| 控车前置 | 必须先抓包拿到 `pinVerifyCode` 才能下发 | 直接下发；只有云端回 `1314`/文案含 PIN 时才弹窗，走 `/app2/api/control/check-pin` 校验后重发 |
| PIN 验证码 | `/app2/api/oauth2login/token/createPinVerifyCode`（不存在） | `POST /app2/api/control/createPinVerifyCode` |
| 控车历史 | `GET /appserver/api/car/getControlActionHistory`（清单里没有） | `POST /app-apigw/vot-api-server/api/v1/logHistory/cmdLogPage` |
| 流量余额 | `GET /app2/api/mall/digital/balance/app`（常量没定义） | 同路径，常量 `Mall.APP` |
| 媒体文件 | `POST /appserver/api/file/getMediaFilesByTaskId`（常量没定义） | 同路径，常量 `File.GETMEDIAFILESBYTASKID` |
| 蓝牙钥匙下发 | 猜测 `cbd-api:9092` / `cbd-ma:9093` | **源码里没有这些域名**。钥匙走原生 `BlueKeyPlugin2`（securityInit→downloadOwnerKey→connectBleNew→sendBleCommand），H5 侧无下发端点 |
| 指令名 | hex→name 里含 `Panorama/CameraOut/FlashLight/Horn/LiftSunroof/OpenAir` | 真表 20 条，上述均不在其中（寻车/拍照/泊车走蓝牙或原生页） |

> 关于签名：`CryptoUtils.generateSign()` / `getRequestHeaders()` 已标 `@Deprecated` 并写明原因。
> 那套 appId/appSecret 签名不属于当前这个 App 版本，继续带 `sign` 头只会被判非法参数。

---

## 3. 新增文件

| 文件 | 作用 |
| --- | --- |
| `api/EnvConfig.kt` | 5 套网关环境（dev / pre / test / 腾讯云 / 正式）+ baseUrl 覆盖 + `vcs-app-id` + ostsp 路由 + isNev 持久化 |
| `api/ApiEndpoints.kt` | **378 条接口常量**，75 个分组，自动生成（`tools/gen_kotlin_endpoints.py`） |
| `api/ApiCode.kt` | 响应码语义（0 / 2 / 46000 / 1005 / -1000 / 1314）+ `ApiException` + `Envelope` 解包 |
| `api/ControlCommands.kt` | **真指令表**：20 条云端 cmd、38 条按钮去重后 25 项、能力组、档位取值域、旧 hex 兼容映射 |
| `assets/api_catalog.json` | 接口清单（排障/检索用） |
| `tools/gen_kotlin_endpoints.py` | 接口常量生成器 |
| `tools/verify_merge.py` | 静态校验（无 JDK 时的替代验证） |
| `docs/REPORT.md` `API.md` `PROTOCOL.md` `BRIDGE.md` | 逆向分析全套文档 |

## 4. 改动文件

| 文件 | 改了什么 |
| --- | --- |
| `api/CarApiClient.kt` | 整体重写：统一 `exec()`（token 注入 query、过期刷新重放、1005 踢线、-1000 静默）；单飞刷新；车况字段兼容真/旧两套命名；控车改 query 参数 + 900ms×12 轮询；补 PIN 四件套、车详情、历史分页、媒体文件 |
| `utils/CryptoUtils.kt` | 新增 `encryptRsaPkcs1()`（登录密码用）；OAEP 保留但标注非默认；签名相关全部 `@Deprecated` |
| `MainActivity.kt` | `doControl` 支持"按需 PIN"、按指令通道自动切蓝牙；设置菜单新增「网关环境切换」「接口自检」 |
| `CarControlApplication.kt` | 启动时 `EnvConfig.load()`，并把登录态同步给网络层 |

---

## 5. 指令通道模型（`ControlCommands`）

```kotlin
when (ControlCommands.resolve(cmdType)?.channel) {
    CommandChannel.CLOUD      -> 云端 POST /app2/api/control/execute
    CommandChannel.BLE_ONLY   -> 蓝牙（寻车、闪灯）
    CommandChannel.NATIVE_ONLY-> 原生页面（拍照、遥控泊车、远控泊车）
    CommandChannel.UNVERIFIED -> 指令表里没有，别发
}
```

UI 里 `ControlCommand` 枚举（18 条 hex/名字）保留不动，`ControlCommands` 通过 `legacyTypes` 把它们映射到真 cmd，
所以 `MainActivity` 的调用点一行不用改。

---

## 6. 已验证 / 未验证

**已验证（静态）**
- `tools/verify_merge.py`：25 处 `ApiEndpoints.*` 引用全部存在；`CarApiClient` 58 个公开成员与 UI 调用一致；
  15 个 .kt 括号配平；`ControlCommand` 18 条枚举全部有映射；无未定义 `API_*` 常量。

**未验证（本机缺 JDK + Android SDK，`local.properties` 指向的 `E:\android-sdk` 已不存在）**
- 真实编译与打包；
- 真机与真车链路的响应结构（车况字段已按真/旧两套命名做兼容，但 `cmdLogPage` 的分页字段名是按命名推断的）。

拿到 JDK 17 + Android SDK 34 后：

```bash
cd F:\ChanganCarControl_build2
gradlew.bat assembleDebug
python tools\verify_merge.py     # 编译前先跑这个，能快速定位我漏改的引用
```

---

## 7. 交叉参考（同一套协议的 Web 实现）

另有一套零构建的 H5 复刻（`C:\Users\16609\Documents\deepseek-harness\default-workspace\changan_rewrite\web`），
里面 `core/http.js` / `core/control.js` 与这里的 `CarApiClient` 是同一套协议语义的两种语言实现，
带本地 mock 后端，可以不连真车就把「登录 → 车列表 → 车况 → 下发 → 轮询 → 车况变化」跑通，用来对照排障很快：

```bash
cd ...\changan_rewrite
python mock/serve.py 8080     # 打开 http://127.0.0.1:8080/
python -m http.server         # 或任意静态服务器
```

对照点：同一条指令在 Web 侧走 `execute → taskId → 轮询`，在 Android 侧走
`CarApiClient.executeCommand → pollTaskResult`，两边参数与路径必须完全一致。

## 8. 下一步建议（按性价比）

1. **真机跑「接口自检」**：设置 → 接口自检，一次打印 token 刷新 / 车列表 / 车况三段结果，失败点直接可见。
2. **补车况字段**：真机自检输出里贴一份 `car_data` 原文，我按实际字段补 `parseCarStatus`（现在是双命名兼容，可能仍缺）。
3. **蓝牙钥匙**：需要接厂商 SDK（GD/ST）。`BleManager` 现有的帧格式是自造的，真车握手要按 `BlueKeyPlugin2` 的服务/特征 UUID 重做。
4. **指令补全**：`openFragrance/seatHeating` 这类带 value 的，UI 目前只发 `value=1`，要按 `ControlCommands.valueRangeFor()` 做档位选择器。
