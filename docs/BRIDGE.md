# Cordova 插件桥（54 个）

来源：`assets/zhixing/cordova_plugins.js` + `assets/zhixing/plugins/**/*.js`（全部明文）。
重写时按此表决定"哪些必须原生、哪些可以纯 Web 实现"。

## 一、长安全自研（必须自己实现）

| 插件 id | 服务名 | 关键方法 | 业务含义 | 纯 Web 可替代？ |
| --- | --- | --- | --- | --- |
| `cn.com.changan.cordova.plugin.bluetoothkey.BlueKeyH5` | `BlueKeyH5` | `reqControlCarFromH5` `connectBleFromH5` `parkingCommandFromH5` `getBluetoothStateFromH5` | H5 直连 BLE（遥控泊车） | 否（需 Web Bluetooth + 密钥） |
| `cn.com.changan.cordova.plugin.bluetoothkey.OSBleKeyPlugin` | `OSBleKeyPlugin` | `shareKey` `getShareToMe` `getShareToOther` `deleteShareKey` `givebackKey` | 蓝牙钥匙分享/归还（旧） | 否 |
| `com.changan.mobile.bluetoothkey.BlueKeyPlugin` | `BlueKeyPlugin` | 37 个方法：`reqOwnerVirtualKey` `downLoadVirtualKey` `initGDSdk` `startU2f` `parkingCommand` `getOwnerKeys` … | 一代数字钥匙（GD 芯片） | 否 |
| `cn.com.changan.cordova.plugin.privatekey.BlueKeyPlugin2` | `BlueKeyPlugin2` | `securityInit` `downloadOwnerKey` `connectBleNew` `sendBleCommand` `digitalKeyShare` … | 二代数字钥匙（当前主力） | 否 |
| `cn.com.changan.cordova.plugin.accountmanager.AccountManagerPlugin` | `AccountManagerPlugin` | `login` `getToken` `refreshToken` `setPinCode` `ca_payInWechat` `ca_payInAliPay` `applyTheme` | 原生托管登录态 + 支付拉起 | 部分可（登录可 Web，支付需 SDK） |
| `cn.com.changan.cordova.plugin.changanframe.ChanganFramePlugin` | `ChanganFramePlugin` | `getCarConfig` `saveDataToNative` `getDataFromNative` `notifyDataChange` `registerListener` `showDialogLoading` | 微应用数据总线 + 按车下发功能开关 | **可以**（换 BroadcastChannel / 状态库） |
| `cn.com.changan.cordova.plugin.microapp.MicroAppPlugin` | `MicroAppPlugin` | `enterApp` `exitApp` | 微应用进出/热更新 | 可以（路由 + 动态 import） |
| `cn.com.changan.cordova.plugin.messagecenter.MessageCenterPlugin` | `MessageCenterPlugin` | `getMessageTypeTrunks` `getLatestMessage` `requestDataFromCache` `markAsRead` `getUnReadMessage` | 消息中心（原生做分页缓存） | 可以（IndexedDB） |
| `cn.com.changan.cordova.plugin.datarecord.DataUploadPlugin` | `DataUploadPlugin` | `recordAppData` `growingIo` | 埋点 | 可以 |
| `cn.com.changan.cordova.plugin.CommonPlugin` | `CommonPlugin` | `callNative(data)` | 万能转发口（`Plugins.callFunc` 走这里） | 视业务 |
| `cn.com.changan.cordova.plugin.frame.ResetWebview` | `ResetWebview` | — | WebView 复位 | 可以（reload） |
| `com.changan.mobile.myinfo.faceId.FaceDetectPlugin` | `FaceDetectPlugin` | `bindFaceId` | 人脸绑定（活体） | 否（需活体 SDK） |
| `cn.com.changan.cvim.plugin.AppInfo` | `AppInfo` | `getDeviceInfo` `convert` … | 设备信息/编码转换 | 可以（UA / 指纹） |
| `cn.com.changan.cvim.plugin.iChanganCommon` | `iChanganCommon` | 通用 | — | — |
| `cn.com.changan.cvim.plugin.InterfacePlugin` | `InterfacePlugin` | 通用 | — | — |
| `com.changan.caxiaoan.AiaRobotPlugine` | `AiaRobotPlugin` | 语音助手 | 车机语音联动 | 否 |
| `com.foss.push.PushPlugin.PushNotification` | `PushNotification` | 推送注册 | 厂商推送（华为/小米/OPPO） | 否 |

## 二、通用第三方（换 Capacitor 对应插件即可）

`org.apache.cordova.file` / `file-transfer` / `camera` / `inappbrowser` / `device` / `vibration` /
`dialogs` / `splashscreen` / `themeablebrowser` / `com.ionic.keyboard` / `com.yezhiming.cordova.appinfo` /
`org.chromium.zip`（解压热更新包）/ `com.cordova.plugin.baidulocation`（百度定位）/ `Umeng`（友盟）/
`com.ichangan.plugins.packaging`（登录/注册/改密转发到原生）/ `com.ichangan.plugins.reset-webview`。

## 三、能力映射（重写时的分层）

```
┌──────────────────────────────────────────────┐
│ UI 层（Vue3 / uni-app）                       │
├──────────────────────────────────────────────┤
│ 业务层：core/control.js（云端+BLE 状态机）     │
│         api/endpoints.js（399 接口）          │
├──────────────────────────────────────────────┤
│ 能力层：core/bridge.js                        │
│   ├─ 纯 Web 可做：frame / micro / message /   │
│   │   datarecord / appinfo / file / camera    │
│   └─ 必须原生：bluekey ×4 / facedetect /      │
│       accountmanager(支付) / push / aiaRobot  │
├──────────────────────────────────────────────┤
│ 原生层：Capacitor Plugin（Kotlin/Swift）      │
└──────────────────────────────────────────────┘
```

`web/src/core/bridge.js` 已经按这张表把接口定义好，浏览器里自动降级成 mock——
换到真机时只替换 `callNative` 的三行实现即可。
