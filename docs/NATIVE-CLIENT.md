# 原生客户端补遗：io.github.aw1y2z.changan 1.1.5

> 本文档是对**另一个客户端变体**的静态逆向结果，与官方 uni-app（273 MB，`dist/` + 34 个微应用）**并存但不同**：
> 官方客户端走 `vcs-app-id: uni` + 纯 query 参数、无签名；本客户端走 `vcs-app-id: inCall` +
> VCS-HMAC-SHA256 签名的 `openc` 网关，并额外提供 **MQTT 车控通道**与**数字钥匙**服务端地址。
> 这些信息可用来补全 `docs/API.md` 中缺失的网关与鉴权分支。

## 与官方客户端的差异

| 维度 | 官方 uni-app 客户端 | 本客户端（原生 Kotlin，`com.changan.uni` 业务包名） |
| --- | --- | --- |
| APK | `base..apk` 273 MB，uni-app / webview | 24 MB，原生 + `.cywall` 加固 |
| 主网关 | `https://m.iov.changan.com.cn` | 同一网关 + **`https://open.iov.changan.com.cn`（openc）** |
| 请求头 | `vcs-app-id: uni`、`X-VCS-User-Token` | `vcs-app-id: inCall`、`X-VCS-User-Access-Token`、`X-VCS-Timestamp`、`X-VCS-Nonce` |
| 签名 | 无 | `Authorization: VCS-HMAC-SHA256 Signature=…`（服务端下发 `secret_key`） |
| 控车链路 | `POST /app2/api/control/execute` → `getControlInfoByTaskId` | `POST /openc-apigw/vrtm-agent/api/v2/open/car-control/{action}` → `get-control-result` |
| 车辆数据 | `/app2/api/car/data` | 同左 **以及** `POST /openc-apigw/shtu/.../get-car-condition-map`（字段映射） |
| 扫码登录 | 无 | `open.iov` 生成二维码 + `incallapi` 授权换取 `oauth/token` |
| 实时通道 | 无（轮询） | **MQTT `$vdp/{did}/…`**，AES-CBC 加密 |
| 数字钥匙 | `/app2/api/bluetooth/*` | `/app2/api/dk/key/*` + `dck3.iov.changan.com.cn`（G+D cywalltls） |

---

## 1. 目标信息

| 项目 | 值 |
|---|---|
| 包名 | `io.github.aw1y2z.changan` |
| 版本 | 1.1.5（versionCode 183） |
| minSdk / targetSdk | 26 / 34 |
| native 内业务包名 | `com.changan.uni`（`/data/data/com.changan.uni/lk.bin` 等） |
| 加固组件 | `assets/*.cywall`、`libcywall_wrapper.so`(29.9 MB)、`libdkcore.so`(26 KB) |
| 通信库 | OkHttp 4.12、Eclipse Paho MQTT、G+D VKey |
| ABI | 仅 `arm64-v8a` |

## 2. 反编译方式

使用 jadx 1.5.7 + Temurin JRE 17（本机无 JDK，均为便携版）：

```bat
jadx -d out --no-res --no-imports base.apk
```

926 个类，成功 912（14 个 R8 混淆 switch-over-string 失败）。

### 2.1 关键：native 字符串表

域名、接口路径、appKey 等 **55 个常量**不在 DEX 里，而由 `DkCore.str(int)` 在运行时解密：

```java
public final native String str(int i);
```

逆向 `Java_…_DkCore_str`（0x2f94）→ 取串函数（0x58ec）确认算法为 **16 字节循环密钥 XOR**：

| 项 | 地址/值 |
|---|---|
| 索引表 | vaddr `0x1AC8`（u16 偏移 + u8 长度） |
| 密文区 | vaddr `0x1BA4` |
| 密钥 | `c7f1a93b5e2d8046`（ASCII） |
| 条目数 | 55 |

解码脚本见 `tools/decode_dkcore.py`，完整结果见 `docs/dkcore_strings.json`。

## 3. 后端域名

| 域名 | 用途 | 来源 |
|---|---|---|
| `https://open.iov.changan.com.cn` | 开放网关（openc-apigw、oauth、车控下发） | `DkCore.str(0)` |
| `https://m.iov.changan.com.cn` | app2 车主/车机接口 | `DkCore.str(2)` |
| `https://incallapi.changan.com.cn` | 扫码授权换令牌 | `DkCore.str(1)` |
| `https://api.uni.changan.com.cn` | 账号体系（短信登录） | DEX 明文 |
| `https://img.uni.changan.com.cn/` | 图片 CDN | DEX 明文 |
| `dck3.iov.changan.com.cn:443` | 数字钥匙服务端（cywalltls） | `DkCore.str(47)` |
| `cywall3.iov.changan.com.cn:443` | 车控/钥匙 TLS 通道 | DEX 明文 |

## 4. 鉴权与加密

### 4.1 openc 网关签名（`defpackage.ba`）

```
canonical    = METHOD + "\n" + PATH + "\n" + query + "\n" + headers + "\n" + SHA256(body)
stringToSign = "VCS-HMAC-SHA256\n" + timestamp + "\n" + SHA256(canonical)
Authorization = "VCS-HMAC-SHA256 Signature=" + HmacSHA256(secret_key, stringToSign)
```

`secret_key` 由 `POST /oauth/token` 下发并持久化。

### 4.2 app2

- 头：`vcs-app-id: inCall`、`charset: utf-8`、`content-type: application/x-www-form-urlencoded`
- UA 伪装微信小程序：`Mozilla/5.0 (Linux; Android 13; 2211133C) … MicroMessenger/8.0.80 MiniProgramEnv/android`
- 控车加密：`RSA/ECB/OAEPWithSHA-256AndMGF1Padding`（注意：与官方客户端的 PKCS1 不同），公钥取自 `/app2/api/v2/security/key`

### 4.3 账号体系（api.uni）

| Header | 值 |
|---|---|
| `codelab` | `codelabs` |
| `seccode` | RSA-PKCS1(`timestamp+"QQQ"`) |
| `sign` | `MD5(json + timestamp + "hyzh-unistar-5KWJKH291IvadR")` 大写 |
| `x-tenant-app` | `ca-boot-ui-yunli-app` |
| `appversion` / `loginchannel` | `3.1.0` / `3005` |

请求体：`{"paramEncr": base64(AES-CBC-PKCS5(key=timestamp+"aaa", iv=key[0:16], json))}`，
响应 `encr=true` 时同样解密。

### 4.4 二维码授权签名

```
sign = SHA256("appKey=<appKey>&" + 排序后的 k=v 拼接).toUpperCase()
```

## 5. 接口清单

完整机器可读清单：`docs/native-client-endpoints.json`（47 条）。

### 5.1 开放网关（`https://open.iov.changan.com.cn`）

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/oauth/token` | `client_id`、`client_secret`、`grant_type=authorization_code`（或 `refresh_token`）、`redict_uri`、`code` → `access_token`/`refresh_token`/`secret_key`/`uid`/`expires_in` |
| POST | `/oauth/api/qrcode/generate` | 生成扫码登录二维码（`client_id`、`device_id`、`size`、`state`、`appCode=usercenter`、`timestamp`、`nonce`、`sign`） |
| GET | `/oauth/api/qrcode/getQrcodeStatusNoBackend` | 轮询扫码状态 |
| GET | `/openc-apigw/baseMeta/api/v1/car/getCarListByBrandCode` | 品牌车辆列表 |
| GET | `/openc-apigw/vot-api-server/api/v1/product/getProtocolTypeByCarId` | 车辆协议类型 |
| GET | `/openc-apigw/vot-connect-auth-center/api/v1/auth/getAuthTokenByUserId` | MQTT 口令 |
| POST | `/openc-apigw/vot-connect-conf-center/api/v1/device/getConnConf` | MQTT 连接配置（broker + topics） |
| POST | `/openc-apigw/fc/api/v2/open/information/getReceiverInformations` | 消息中心列表 |
| POST | `/openc-apigw/fc/api/v2/open/information/updateInformationStatus` | 消息状态更新 |
| POST | `/openc-apigw/shtu/api/v2/open/car/get-car-condition-map` | 车况字段映射 |
| POST | `/openc-apigw/vrtm-agent/api/v2/open/car-control/{action}` | 车控下发 |
| GET | `/openc-apigw/vrtm-agent/api/v2/open/car-control/get-control-result` | 轮询执行结果 |
| POST | `/open/api/v1.0/car/getList`、`/open/api/v1.0/user/getUserInfo` | 旧版开放接口（form + sign） |

### 5.2 app2（`https://m.iov.changan.com.cn`）

| 方法 | 路径 | 参数 |
|---|---|---|
| POST | `/app2/api/user/login/code` | `mobile` |
| POST | `/app2/api/v2/user/login` | `phone`、`verifyCode`、`needToken`、`isNev`、`type` |
| GET | `/cac/api/v1/oauth2/refresh_token` | `refresh_token`、`client_id=bce34639784c4b159e7ebeda9a5d13bb` |
| POST | `/api/user/logout` | `token`、`isNev`、`type` |
| GET | `/app2/api/user/info` | `token` |
| GET | `/app2/api/user/cars` | `token`、`isNev`、`type` |
| GET | `/app2/api/car/data` | `carId`、`keys=*` |
| GET | `/app2/api/car/location` | `carId`、`mapType=GCJ02` |
| GET | `/app2/api/v2/pin/get-pin-set` | `carId` → `pinSwitch` |
| GET | `/app2/api/v2/security/key` | `token`、`carId` → RSA 公钥 |
| POST | `/app2/api/control/createPinVerifyCode` | 控车校验码 |
| POST | `/app2/api/control/execute`（及 `/v3/`、`/v5/`） | `carId`、`token`、`s` |
| GET | `/app2/api/driving` | `carId`、`startDate`、`endDate` |
| GET | `/app2/api/resource/list`、`/app2/api/file/2d_model` | 资源 |
| GET | `/appserver/api/file/getMediaFilesByUserIdAndCarId` | 媒体文件 |
| GET | `/appserver/api/car/getControlActionHistory` | 控车历史 |
| GET | `/api/car/getControlInfo` | 控车能力 |

控车 body（RSA-OAEP 加密后作为 `s`）：

```json
{"cmd":"00","type":"0","notifyTuType":"0","pin":"<控车码>","pinVerifyCode":"<校验码>"}
```

`cmd`：`00` 解锁、`01` 锁车、`02` 开窗、`03` 关窗、`04` 开后备箱。

### 5.3 车控动作表（`ControlAction`，openc 网关）

| 功能 | action | cmd |
|---|---|---|
| 锁车 / 解锁 | `lockDoor` / `unLockDoor` | `LockDoor` / `UnLockDoor` |
| 远程启动 / 熄火 | `openEngine` / `closeEngine` | `OpenEngine` / `CloseEngine` |
| 开窗 / 关窗 / 车窗微开 | `openWindow` / `closeWindow` / `windowSlit` | `OpenWindow` / `CloseWindow` / `WindowSlit` |
| 开天窗 / 关天窗 | `openDormer` / `closeDormer` | `OpenDormer` / `CloseDormer` |
| 鸣笛 / 闪灯 / 寻车 | `whistle` / `flashLight` / `remoteSearchCar` | 同名 |
| 开空调 / 关空调 | `openAir` / `closeAir` | 同名（空调传 `{"temperature":"22"}`） |
| 开后备箱 / 关后备箱 | `openTrunk` / `closeTrunk` | 同名 |

### 5.4 数字钥匙

| 方法 | 路径 |
|---|---|
| POST | `/app2/api/dk/key/register` |
| POST | `/app2/api/dk/key/share-key` |
| POST | `/app2/api/dk/key/query-key` |
| POST | `/app2/api/dk/key/get-share-record` |
| POST | `/app2/api/dk/key/download-share-key` |

原生 TLS 通道（G+D `cywalltls`，非标准 HTTP）：

- `dck3.iov.changan.com.cn:443`，前缀 `/vkey/appsvr/appsvr/v2/`
- `cywall3.iov.changan.com.cn:443`
- 本地文件：`lk.bin`、`tls.bin`、`tlsin.bin`、`store.db`
- BLE GATT 服务 UUID：`160edd70-4d08-401d-b994-7c905c171728`、
  `5db803c8-3db3-49c8-983f-af3ed48ce849`、`5701cebb-6dac-44e5-80a3-42ca901c06ad`
- 目标 MAC：`84:C6:92:31:C9:74`

## 6. MQTT 车控通道

| 项 | 值 |
|---|---|
| Broker | `getConnConf` 下发 `brokerUrl`，缺端口补 `8883`，最终 `ssl://host:8883` |
| ClientId | `{tuid}_{deviceUuid}_watchCtrl` |
| Username | `tuid`（open 平台 uid） |
| Password | `getAuthTokenByUserId` 的 `authToken` |
| 其它 | cleanSession、15s 连接超时、keepAlive 60s |

| 方向 | 主题 |
|---|---|
| 订阅 | `$vdp/{did}/loginout/res`、`/properties/get/res`、`/properties/report`、`/properties/set/res` |
| 发布 | `$vdp/{did}/loginout/req`、`/properties/get/req` |

`loginout/req` 报文（换取会话密钥）：

```json
{"did":"<did>","r":"<did>_<ms>","v":"v1.0.0","mt":"loginout","z":"unzip",
 "a":0,"e":0,"tf":0,"dt":<ms>,
 "sers":[{"service_code":"login","params":{"encryptEnable":1,"zipType":"gzip","ts":<ms>}}]}
```

响应 `rs[].params.secretKey` 即后续 AES 密钥。

`properties/get/req`：`{"did","dt","e":1,"mt":"properties","r","sers","tf":0,"v":"1.0.0","z":"gzip"}`，
其中 `sers = base64(AES-CBC( base64( gzip( [{"params":{…},"service_code":"car_condition"}] ) ) ))`，
AES key = `secretKey`，IV = `MD5(r)`；响应 `{"rs","r"}` 反向解密。

## 7. 关键常量

| 索引 | 值 | 用途 |
|---|---|---|
| 0 | `https://open.iov.changan.com.cn` | openc base |
| 1 | `https://incallapi.changan.com.cn` | 授权 base |
| 2 | `https://m.iov.changan.com.cn` | app2 base |
| 3 | `/openc-apigw/vrtm-agent/api/v2/open/car-control` | 车控 base path |
| 14 | `WYYL` | appKey |
| 15 | `b235afd313004785bfde580c188c47bb` | oauth client_id |
| 16 | `YjIzNWFmZDMxMzAwNDc4NQ==` | client_secret / nonce |
| 18 | `bce34639784c4b159e7ebeda9a5d13bb` | app2 refresh client_id |
| 47 | `dck3.iov.changan.com.cn` | DK 服务端 |
| 48 | `/vkey/appsvr/appsvr/v2/` | DK 前缀 |

其他：uni 签名盐 `hyzh-unistar-5KWJKH291IvadR`；DkCore 表 XOR 密钥 `c7f1a93b5e2d8046`。

> 以上均为 APK 内的公开客户端标识与服务端下发值，不含任何用户凭证。
