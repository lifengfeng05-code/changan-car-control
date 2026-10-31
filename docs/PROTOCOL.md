# 车控协议（逆向还原）

## 1. 双通道

```
┌─────────────┐   ① POST /app2/api/control/execute      ┌────────────┐
│ H5 / 客户端 │ ───────────────────────────────────────► │  车联网云   │
│             │        (query: carId, cmd, token ...)    │  app2 网关  │
│             │ ◄──────── { taskId } ─────────────────── │            │
│             │   ② POST /api/car/getControlInfoByTaskId │            │
│             │ ───────────────────────────────────────► │            │
│             │ ◄── { status, finish, msg }（轮询）───── │            │
└─────────────┘                                          └─────┬──────┘
       │                                                       │ TLV / MQTT
       │ ③ 蓝牙通道（离线/近车）                                 ▼
       │  bridge.bluekey.connectBleNew → sendBleCommand    ┌──────────┐
       └──────────────────────────────────────────────────►│  T-BOX   │
                                                            │  + 车控  │
                                                            └──────────┘
```

原 App 用一个 `carProtocol` 标记（`localStorage.carProtocol = "tlv" | "mqtt"`）决定走哪条云通道，
判定接口是 `POST /app-apigw/vot-api-server/api/product/getProtocolTypeByCarId`（返回 `protocolType`）。
MQTT 通道的返回结构不同：车况在 `data.serviceConditionList[]` 里，按 `serviceCode === 'car_condition'` 取
`serviceDetailList[].realTimeCarCondition`，再用 `attrCode` 建索引。

**重写实现**：`web/src/core/control.js`
- 云端：`execute()` → `pollResult()`（默认 12 次 × 900 ms）
- 蓝牙：`controlBle()`（先 `connectBle`，再 `sendBleCommand`）
- 入口 `control(carId, cmd, {channel:'BLE'|'CLOUD'})`

## 2. 指令表（20 条，来自 `assets/control_config.json`）

| 指令 | 语义 | 分组 configId |
| --- | --- | --- |
| `LockDoor` | 闭锁 | doorBtn |
| `UnLockDoor` | 解锁 | doorBtn |
| `OpenEngine` | 远程启动 | engineBtn |
| `CloseEngine` | 熄火 | engineBtn |
| `OpenWindow` | 开窗 | — |
| `CloseWindow` | 关窗 | — / WindowSeamsBtn |
| `WindowSlit` | 车窗留缝 | WindowSeamsBtn |
| `OpenDormer` | 天窗起翘 | — |
| `CloseDormer` | 关天窗 | — / SkylightWarpingBtn |
| `SkyWindowLiftUp` | 天窗起翘（新车型） | SkylightWarpingBtn |
| `OpenTrunk` | 开后备箱 | trunkBtn |
| `CloseTrunk` | 关后备箱 | trunkBtn |
| `SeatHeating` | 座椅加热（带 position/value） | seatBtn / noSubSeatHeat |
| `SteeringWheelHeating` | 方向盘加热（开/关同一指令 + value） | SteeringWheelHeat |
| `OpenFragrance` | 香氛开 | Fragrance |
| `CloseFragrance` | 香氛关 | Fragrance |
| `openUltraVioletLight` | 智能杀菌开 | uvgi |
| `closeUltraVioletLight` | 智能杀菌关 | uvgi |
| `unlockChargingGun` | 慢充枪解锁 | chargeLock |
| `musicLightShow` | 灯光秀 | MusicLightShow |

> 注意：`SteeringWheelHeating` / `SeatHeating` / `OpenFragrance` 这类"开关同指令"的，靠 `value`（以及 `position`）区分档位，
> 不是两条指令。`control_config.json` 里同一 label 出现两次就是这个原因。

## 3. 车况字段（`POST /app2/api/car/data`，`keys:"*"`）

| 字段 | 含义 | 取值 |
| --- | --- | --- |
| `lockStatus` | 车门锁 | 0 未锁 / 1 已锁 |
| `doorStatus` | 车门 | 0 全关 / >0 有门开 |
| `windowStatus` | 车窗 | 0 关 / 1 开 |
| `dormerStatus` | 天窗 | 0 关 / 1 开 |
| `trunkStatus` | 后备箱 | 0 关 / 1 开 |
| `engineStatus` | 发动机 | 0 熄火 / 1 启动 |
| `acStatus` | 空调 | 0 关 / 1 开 |
| `temperature` | 车内温度 | ℃ |
| `batteryPercent` | 动力电池 SOC | % |
| `evMiles` / `fuelMiles` | 续航 | km |
| `chargeStatus` | 充电状态 | 0 未充 / 1 充电中 / 2 已满 |
| `tirePressure` | 四轮胎压 | kPa 数组 |
| `totalMileage` | 总里程 | km |
| `updateTime` | 车况时间 | `YYYY-MM-DD HH:mm:ss` |

> 字段名在 MQTT 通道下变成 `attrCode`，语义一一对应；实现 `core/control.js#carData` 已兼容 `keys:"*"` 全量返回。

## 4. 轮询状态机

```
execute → taskId ──► 轮询 getControlInfoByTaskId
                      ├─ status=SUCCESS & finish=true → 成功（刷新车况）
                      ├─ status=FAILED              → 失败（展示 msg，如 PIN 错误/车辆无响应）
                      ├─ status=PENDING             → 继续（间隔 900ms，最多 12 次 ≈ 11s）
                      └─ 超时                        → TIMEOUT（提示"车辆未响应"）
```

原 App 还有 `getControlInfo`（旧版，无 taskId，按 carId 轮询）与 `getControlInfoByTaskId` 两套，保留 taskId 版即可。

## 5. 控车密码（PIN）

| 接口 | 用途 |
| --- | --- |
| `POST /app2/api/control/check-pin` | 校验 PIN（错误返回 `1314`） |
| `POST /app2/api/control/set-pin` | 设置 PIN |
| `POST /app2/api/control/change-pin` | 修改 PIN |
| `POST /app2/api/control/reset-pin` | 重置 PIN（走短信验证码） |
| `POST /app2/api/control/createPinVerifyCode` | 创建 PIN 时发验证码 |
| `POST /app2/api/v5/control/get-pin-expiration` | PIN 有效期查询 |
| `GET  /app2/api/v5/control/set-pin-expiration` | PIN 有效期设置 |

## 6. 蓝牙钥匙调用序列（BlueKeyPlugin2）

```
securityInit(userId, token, carId)              初始化安全环境（芯片握手）
queryAllKeys(userId, token, carId)              本地/云端钥匙列表
downloadOwnerKey(userId, token, carId)          下载车主钥匙（证书链注入）
connectBleNew(keyId)                            连接车辆 BLE
sendBleCommand(cmd, keyId)                      下发指令（cmd 同上表）
getBluetoothState()                             BLE 可用性
getNetworkAndCount()                            网络/钥匙计数（判断能否离线）
disConnectBle()                                 断开
```

分享/回收：`digitalKeyShare` / `digitalKeyReturn` / `digitalKeyConfiscated` / `digitalKeyDelete` /
`digitalKeyAcceptDownload` / `digitalKeySelectShareKeysRecord`。
泊车：`parkingCommand(operate, carId)`（`BlueKeyH5` 里是 `parkingCommandFromH5`）。

> 这部分**无法纯 H5 复刻**：密钥材料在 TEE/安全芯片内，必须接厂商 SDK（GD/ST）。

## 7. 抓包/复刻提示

1. token 在 query 和 header 两处都有（不同微应用实现不同，carList 用 `X-VCS-User-Token`，carAPA 用 `token` 参数）。
2. POST 的业务参数大多在 **URL query**，body 为空 —— 别只抓 body。
3. 车控有防重放窗口（同一 cmd 短时间内重复下发会被丢弃或幂等），压测时注意。
4. `vcs-app-id` 不对会直接拿不到车列表（`uni` 对应新能源+燃油全量）。
