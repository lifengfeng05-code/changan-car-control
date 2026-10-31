# APK 逆向分析报告

样本：`C:\Users\16609\Desktop\转换\base..apk`（273 MB，`base..apk`）
应用：长安汽车「智慧云控 / inCall」类车主 App（包内标识 `cn.com.changan.*`、`cvim.*`、微应用前缀 `micro.cn.com.uni.*`）
分析时间：2026-10-31

---

## 1. 结论先讲

| 项目 | 结果 |
| --- | --- |
| 应用形态 | **原生外壳 + Cordova + 34 个独立打包的 Vue3 微应用（微前端）** |
| Java 层可读性 | **不可读**。`classes.dex` 仅 10 KB（壳），真实 dex 在 `assets/ijiami.dat`(37 MB) + `assets/ijiami.ajm`(13 MB) 内，由爱加密/IJiami + `libcywall_wrapper.so` 保护 |
| 前端层可读性 | **可读源码级**。微应用是 webpack 4 `eval` 打包，`//# sourceURL=webpack:///E:/mobile_project/incall-nuwa/...` 把原始工程路径全部泄露，模块源码以可读 ES5 形式内嵌 |
| 已还原 | 384 个原始模块（其中 187 个源码/样式文件已落地到 `decompiled/`） |
| 已抽取接口 | **399 个**（`docs/API.md`、`web/src/api/endpoints.js`） |
| 车控指令 | **20 条**指令名 / 38 条 UI 按钮定义（`assets/control_config.json`，已整表落地） |
| 原生插件 | **54 个** Cordova 插件，其中 11 个是长安全自研（蓝牙钥匙、微应用、消息中心等） |
| 重新实现难度 | 混编层 ≈ 可直接照搬；车控云端链路 ≈ 抓包即可复刻；**蓝牙钥匙整车链路 ≈ 需要原生 BLE + 安全芯片（GD/ST）配合，是唯一硬骨头** |

一句话：**这个 App 的"业务"几乎全在 H5 里，Java 层只是壳 + 硬件能力。重写一个同类软件，把 `decompiled/` 里的 services/http 层照搬 + 原生桥自己实现，就够用了。**

---

## 2. 安装包结构

```
base..apk (273MB)
├── classes.dex                 10 KB      ← 加固壳，只有 Application + 解密引导
├── assets/
│   ├── ijiami.dat              37 MB      ← 加密后的真实 dex
│   ├── ijiami.ajm              13 MB      ← 加密后的资源/so
│   ├── appConfig               environment=UI_FOR_SN
│   ├── control_config.json     38 条车控按钮定义（明文！）
│   ├── cafucconfigcommon_car_function_config.xml   功能开关（按车型）
│   ├── capk.properties         EMV 支付参数（银行卡受理）
│   └── zhixing/                ← 微前端容器
│       ├── cordova.js / cordova_plugins.js          54 个插件注册表
│       ├── module_upgrade.json                      热更新清单
│       ├── car_function_config.xml                  页面级功能开关
│       ├── plugins/             Cordova 插件 JS 桥（89 个文件）
│       └── micro.cn.com.uni.*/  34 个 Vue3 微应用（Vite 构建，-legacy- 分块）
├── assets/dist/                ← 另一个 Vue2/Vue CLI 应用（后台/工具箱页）+ DevApp
├── assets/DevApp/              ← 内嵌的调试/运营后台（Vue CLI 多版本共存，app.<hash>.js ×4）
├── lib/arm64-v8a/              81 个 so：高德/百度地图、腾讯音视频、人脸活体、
│                                FFmpeg 三套（ijk/tx/rx/LanSong）、PDFium、SQLCipher、
│                                蓝牙钥匙 libE5/libincallsignkey、安全 libcywall
└── res/ + resources.arsc       3.2 MB
```

### 34 个微应用（= 功能地图）

`authentication`（认证/实名/活体）· `carList`（车辆列表）· `carModelControl`（3D 车模控制）·
`carAPA`（自动泊车辅助）· `sentinelMode` / `sentinelModeV2`（哨兵模式）· `remoteUpgrade` / `V2`（OTA）·
`remoteAnswer`（远程应答）· `remotePhoto`（远程拍照）· `keDaKey`（蓝牙钥匙引导）· `oneButtonStart` / `Create`（一键启动场景）·
`cubeScene` / `cubeScenePro`（场景编排/自定义脚本）· `drivingTrack`（轨迹）· `carReport` / `V2`（车况报告）·
`controlHistory`（控车历史）· `cloudCar`（云车机）· `tencentCar`（腾讯车联）· `serviceMall` / `skinShop`（服务商城/皮肤）·
`securityGuard`（安全卫士）· `maintainNew`（保养）· `carMessage`（消息）· `ushare` / `newUshare`（分享）· `cartestNew`（车检）

---

## 3. 技术栈判定

| 层 | 技术 | 证据 |
| --- | --- | --- |
| 容器 | Cordova（不是 Capacitor） | `assets/zhixing/cordova.js`、`cordova_plugins.js`、`window.cordova.exec` |
| 微前端 | 每个微应用独立 Vite 包，`System.register` 分块 | `micro.*/assets/index-legacy-*.js` 里 `System.register(["./components-legacy-...js"], ...)` |
| 框架 | Vue 3（SFC 编译产物 `_vue_type_style_index_0_scoped_*`） | carList 分块文件名 |
| 老页面 | Vue 2 + webpack 4 + vue-loader 15 | `decompiled/**/*.vue`、`babel-loader@8`、`cache-loader` |
| 状态 | Vuex（`@changan-incall_shared/vuex/store.js`） | 还原出的 store.js |
| HTTP | axios 0.16.2 + qs 6.11 + 自研拦截器 | `@changan-incall_shared/axios/http.js` |
| 加密 | jsencrypt 3.0（RSA）+ 服务端下发公钥 | `authentication/utils/jsEncryptDecode.js`、`/app2/api/security/key` |
| 地图 | 高德 + 百度双 SDK | `libAMapSDK_MAP_v1x`、`libBaiduMapSDK_map_v7_5_0` |
| 人脸 | 自研 `libautofaceid` / `libliveness` / FaceDetectPlugin | 活体+人脸绑定 |
| 支付 | EMV（`capk.properties`）+ 微信/支付宝插件 | `AccountManagerPlugin.ca_payInWechat/AliPay` |
| 加固 | 爱加密 IJiami + cywall（VMP） | `ijiami.dat/ajm`、`libcywall_wrapper.so` 30 MB |

---

## 4. Java 层为什么拿不到，怎么绕

1. `classes.dex` 只有 10 KB —— 典型加固壳：`Application.attachBaseContext` 里解密 `ijiami.dat` 并 `DexClassLoader` 加载。
2. `libcywall_wrapper.so` 29.9 MB 是 VMP/控制流平坦化壳，静态还原成本极高。
3. **不需要硬刚**：业务逻辑在 H5。真正的原生能力边界已经由 `assets/zhixing/cordova_plugins.js` + `plugins/**/*.js` 完整暴露（见 `docs/BRIDGE.md`），
   即"原生能做什么"这件事已经全透明了，只剩"原生怎么实现"没拿到 —— 而蓝牙钥匙那部分本来也要按芯片厂商 SDK 重写，不是抄能解决的。

如果要进一步下钻原生层，路径（按性价比排序）：

1. **动态**：`frida -U -f <pkg> -l hook.js`，hook `DexClassLoader`/`InMemoryDexClassLoader` 拿解密后的 dex → dump 到磁盘 → jadx 反编译。
2. **内存 dump**：`frida-dexdump -U -f <pkg>`，配合 `Objection` 关掉 ptrace 反调试。
3. **静态**：从 `libcywall_wrapper.so` 的 JNI_OnLoad 找解密表；工作量最大，通常不值得。
4. **网络**：因为鉴权头是明文的（`X-VCS-User-Token`），直接对真实 App 抓包比拆壳划算得多（见第 6 节）。

---

## 5. 混编层还原（本次最大的收获）

webpack 4 的 `eval` 打包把每个模块写成：

```js
"../../changanModules/@changan-incall_shared/axios/http.js": function(module, exports, __webpack_require__) {
  eval('...模块源码...\n//# sourceURL=webpack:///E:/mobile_project/incall-nuwa/...');
}
```

所以要做的只是：**定位 `eval("` 起点 → 配对引号 → 反转义 → 用 `sourceURL` 当文件名落盘**。
脚本 `tools/unpack_src.py`（在 `re_changan/` 里跑过）完成了这件事，产出 384 个模块、原始目录结构完整，
其中 187 个 js/vue/css 已放进 [`decompiled/`](./decompiled/INDEX.md)。

原始工程路径还原（可反推作者机器与仓库结构）：

```
E:/mobile_project/incall-nuwa/
├── changanModules/@changan-incall_shared/     ← 公共库（axios / Storage / vuex / ca-ui / globalFunc）
├── changanModules/@changan-incall_static/     ← 静态组件（picker / mqtt）
├── microapps/                                 ← 34 个微应用（carAPA / cubeScene / authentication ...）
└── packagesV3/icons/                          ← 图标字体
```

**最值钱的五个文件**（重写时基本可以直接照抄语义）：

| 文件 | 作用 |
| --- | --- |
| `decompiled/E_/.../axios/http.js` | axios 实例 + 请求/响应拦截器（token 注入、过期刷新、单点登录、错误码） |
| `decompiled/E_/.../axios/Plugins.js` | 原生插件统一入口（`Plugins.callFunc({Func:'carControl'})`） |
| `decompiled/E_/.../axios/updateToken.js` | token 刷新单飞 + 排队重放 |
| `decompiled/E_/.../axios/getData.js` | 91 KB 的接口字典（所有业务接口的原始封装） |
| `decompiled/authentication/utils/jsEncryptDecode.js` | 敏感字段 RSA 加密（公钥动态下发 + `secretKeyMap` 重试机制） |

---

## 6. 网络与鉴权（已完全掌握）

### 6.1 环境表（`src/config/env.js` 原样还原）

| key | 环境 | baseUrl |
| --- | --- | --- |
| DEBUG | 开发 | `http://tspdemo.changan.com.cn` |
| DEBUG_NO_NET_DEBUG | 预生产 | `https://pre-m.iov.changan.com.cn` |
| TSP_TEST | 测试 | `https://test-m.iov.changan.com.cn` |
| TSP_Tencent | 腾讯云 | `https://cloud.incallapi.changan.com.cn` |
| **RELEASE** | 正式 | **`https://m.iov.changan.com.cn`** |

另有：`localStorage.baseUrl` 可覆盖（推送唤醒场景由原生写入）；`/driverCenter/`、`/openService/` 前缀请求会切到
`https://ostsp.changan.com.cn`；`/cac/` OAuth 刷新用 `client_id=bce34639784c4b159e7ebeda9a5d13bb`。

### 6.2 请求约定（原 `http.js` 行为，已 1:1 复刻到 `web/src/core/http.js`）

- 头：`vcs-app-id: <uni|inCall|kaicheng|qiyuan|mazda>`；早期版本用 `X-VCS-User-Token`（carList 微应用实现）
- 参数：`token`、`deviceId`、`isNev` 自动注入；`istoken:false` 可跳过
- 本地控制字段（**不发给后端**）：`toast`、`loading`、`ErrorAutoProjectile`、`needQs`、`dataTag`、`secretKeyMap`
- 数组参数序列化：`arrayFormat=repeat`（`a=1&a=2`）
- POST 的参数也走 **query string**（axios `params` 行为）—— 抓包时注意，body 往往是空的
- 超时 15 s；loading 超过 1 s 才显示

### 6.3 错误码

| code | 含义 | 处理 |
| --- | --- | --- |
| 0 / 2xx | 成功 | — |
| `2` / `"2"` / `46000` | token 过期（`success:false`） | 刷新 token 后**重放原请求**，并发请求排队 |
| `1005` | 单点登录被踢 | 清会话 + 跳登录 |
| `-1000` | 静默错误 | 不弹窗 |
| `1314` | 需要强提示的业务错误 | 强制 toast |
| 其它 | `msg` 弹 toast + reject | — |

### 6.4 敏感字段加密

`/app2/api/security/key` 返回 RSA 公钥（base64，无 PEM 头尾）→ `jsencrypt` 加密 `password`/`mobile` 等字段 →
`secretKeyMap` 记录明文用于"公钥过期后重新加密重试"。**这是服务端动态发钥，没有硬编码密钥可抄。**

---

## 7. 车控链路（核心，详见 `docs/PROTOCOL.md`）

两条通道：

1. **云端 TLV/MQTT**：`POST /app2/api/control/execute`（参数在 query）→ `taskId` → 轮询 `POST /api/car/getControlInfoByTaskId` 直到 `finish`。
   车况：`POST /app2/api/car/data {carId, keys:"*"}` 返回键值对（`lockStatus`/`engineStatus`/`batteryPercent`...）。
2. **蓝牙 BLE**：`BlueKeyPlugin2.downloadOwnerKey` 下钥匙 → `connectBleNew` → `sendBleCommand(cmd)`，**离线可用**，也是"无感解锁"的基础。

指令名（20 条，来自 `control_config.json`）：

```
LockDoor / UnLockDoor            OpenEngine / CloseEngine
OpenWindow / CloseWindow / WindowSlit
OpenDormer / CloseDormer / SkyWindowLiftUp
OpenTrunk / CloseTrunk           SeatHeating
SteeringWheelHeating             OpenFragrance / CloseFragrance
openUltraVioletLight / closeUltraVioletLight
unlockChargingGun                musicLightShow
```

功能开关分两层：`car_function_config.xml`（页面级，按 `pageCode`）+ `configId`（按钮级，如 `doorBtn`、`engineBtn`），
后端按 VIN/车型下发，前端做"有就显示"。重写时这套机制建议原样保留 —— 这是多车型复用的关键。

---

## 8. 原生能力边界（54 个插件，摘出 11 个自研的）

见 `docs/BRIDGE.md`。要点：

- **`BlueKeyPlugin` / `BlueKeyPlugin2` / `BlueKeyH5`**：三代蓝牙钥匙实现，控制/分享/回收/U2F/泊车
- **`ChanganFramePlugin`**：微应用间数据总线 + 按车下发功能配置 + 宿主 loading
- **`MicroAppPlugin`**：微应用进出（对应 34 个包的热更新）
- **`AccountManagerPlugin`**：原生托管登录态（含无感登录、Pin 码、支付拉起）
- **`MessageCenterPlugin`**：消息本地缓存 + 增量刷新（App 侧做分页缓存，减少请求）
- **`DataUploadPlugin`**：埋点（GrowingIO）
- 通用：file / file-transfer / camera / inappbrowser / keyboard / splashscreen / vibration / zip / baidulocation / umeng / push

---

## 9. 重写建议（本次交付的路线）

| 模块 | 建议实现 | 理由 |
| --- | --- | --- |
| 容器 | **uni-app 或 Capacitor**（不建议再上 Cordova） | 老 Cordova 插件生态停更；Capacitor 的 plugin 模型更清晰 |
| 微前端 | 保留"一功能一包"，但用 Vite + Module Federation 或单 SPA 分包 | 34 个包是为了热更新和团队并行，不是技术必要 |
| HTTP 层 | 直接照搬本仓库 `web/src/core/http.js` 语义 | 后端契约没变，拦截器逻辑就是"正确实现" |
| 车控 | 照搬 `web/src/core/control.js`：下发 + 轮询 + BLE 降级 | 状态机已被现网验证 |
| 指令表 | 用 `web/src/config/controlCommands.js` | 从 APK 整表导出，无需再猜 |
| 蓝牙钥匙 | **必须按芯片厂商 SDK 重写**（GD/ST 车规安全芯片），参考 `BlueKeyPlugin2` 的调用序列 | 涉及密钥注入/证书链，抄不到 |
| 地图/人脸/视频 | 换公版 SDK（高德/腾讯/虹软） | 原包也是买的三方 SDK |
| 加固 | 不需要；自研则用 R8 + 白盒 AES | 原包加固只是防抄，重写无意义 |

**不建议**做的事：硬拆 `libcywall_wrapper.so`（30 MB VMP，投入产出极低）、还原 Java 业务逻辑（业务本来就在 H5）。

---

## 10. 本次分析产物清单

| 路径 | 内容 |
| --- | --- |
| `docs/REPORT.md` | 本文件 |
| `docs/API.md` | 399 个接口的完整目录（自动生成） |
| `docs/PROTOCOL.md` | 车控协议：指令表、状态字段、双通道、轮询状态机 |
| `docs/BRIDGE.md` | 54 个 Cordova 插件 → 业务能力映射 |
| `decompiled/` | 187 个还原出的原始模块（含 `INDEX.md`） |
| `web/` | 重写后的可运行客户端（无构建、ESM） |
| `tools/gen_api.py` | 接口目录生成器 |
| `mock/` + `web/src/mock/` | 本地模拟后端 |
