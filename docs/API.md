# 接口目录（逆向自动生成）

共 **399** 个接口，来自 APK 内 34 个微应用 + 主包 `dist` 的业务代码。

> 全部接口前缀为 `ENV.baseUrl`（正式环境 `https://m.iov.changan.com.cn`）。
> 公共参数（`token` / `deviceId` / `isNev`）由 `core/http.js` 自动注入，请求头携带 `vcs-app-id`。

## AI

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| POST | `/appserver/AI/getAnswer` | `api.appserverAIGetAnswer` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/AI/getHotQuestion` | `api.appserverAIGetHotQuestion` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/AI/getTucaoContentType` | `api.appserverAIGetTucaoContentType` | ErrorAutoProjectile | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |

## api

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| POST | `/api/car/control` | `api.apiCarControl` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/car/controlAuth` | `api.apiCarControlAuth` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/car/getControlInfo` | `api.apiCarGetControlInfo` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/car/getControlInfoByTaskId` | `api.apiCarGetControlInfoByTaskId` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/car/getControlStatus` | `api.apiCarGetControlStatus` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/car/getRemainWakeupTimes` | `api.apiCarGetRemainWakeupTimes` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/car/shareDigitaKey` | `api.apiCarShareDigitaKey` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/car/wakeupTu` | `api.apiCarWakeupTu` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/device/getOtaUpgradeProcess` | `api.apiDeviceGetOtaUpgradeProcess` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/device/getTboxUpdatePackage` | `api.apiDeviceGetTboxUpdatePackage` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/device/getUpdatePackage` | `api.apiDeviceGetUpdatePackage` | ErrorAutoProjectile, deviceType, loading, toast, tuid | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/device/tboxUpdatePackageDownload` | `api.apiDeviceTboxUpdatePackageDownload` | ErrorAutoProjectile, taskId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/device/tboxUpdatePackageInstall` | `api.apiDeviceTboxUpdatePackageInstall` | ErrorAutoProjectile, taskId, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/device/updatePackageInstall` | `api.apiDeviceUpdatePackageInstall` | ErrorAutoProjectile, taskId, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/user/create` | `api.apiUserCreate` | authcode, imgPath, mobile, password, username | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/user/faceIdDelete` | `api.apiUserFaceIdDelete` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/user/getFaceIdRegisterList` | `api.apiUserGetFaceIdRegisterList` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/user/getReplyStatus` | `api.apiUserGetReplyStatus` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/user/getUserTucaoAll` | `api.apiUserGetUserTucaoAll` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/user/login` | `api.apiUserLogin` | checkCode, mobile, password, phone, refreshToken | dist, micro.cn.com.uni.authentication |
| POST | `/api/user/logout` | `api.apiUserLogout` | token | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/user/mobileLogin` | `api.apiUserMobileLogin` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/user/tucao` | `api.apiUserTucao` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/user/tucaoIsExsit` | `api.apiUserTucaoIsExsit` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/api/user/tucaoReply` | `api.apiUserTucaoReply` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/api/v2/car/get-detail-by-vin` | `api.apiV2CarGetDetailByVin` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/actives/isInvolevdActivity` | `api.app2ApiActivesIsInvolevdActivity` | ErrorAutoProjectile, activityId, carId, loading, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/ad/` | `api.app2ApiAd` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/bluetooth/auth_code` | `api.app2ApiBluetoothAuthCode` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/bluetooth/check_code` | `api.app2ApiBluetoothCheckCode` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/car-report/car-energy-trend` | `api.app2ApiCarReportCarEnergyTrend` | - | micro.cn.com.uni.carReport, micro.cn.com.uni.carReportV2 |
| GET | `/app2/api/car-report/car-report-day` | `api.app2ApiCarReportCarReportDay` | - | micro.cn.com.uni.carReport, micro.cn.com.uni.carReportV2 |
| GET | `/app2/api/car-report/car-report-month` | `api.app2ApiCarReportCarReportMonth` | - | micro.cn.com.uni.carReport |
| GET | `/app2/api/car-report/get-status` | `api.app2ApiCarReportGetStatus` | - | micro.cn.com.uni.carReport, micro.cn.com.uni.carReportV2 |
| GET | `/app2/api/car-report/getCarUseReportMonth` | `api.app2ApiCarReportGetCarUseReportMonth` | - | micro.cn.com.uni.carReportV2 |
| GET | `/app2/api/car-report/mileage-rank-like` | `api.app2ApiCarReportMileageRankLike` | - | micro.cn.com.uni.carReportV2 |
| GET | `/app2/api/car-report/mileage-rank-list` | `api.app2ApiCarReportMileageRankList` | - | micro.cn.com.uni.carReportV2 |
| GET | `/app2/api/car-report/mileage-rank-my` | `api.app2ApiCarReportMileageRankMy` | - | micro.cn.com.uni.carReportV2 |
| POST | `/app2/api/car/authUser` | `api.app2ApiCarAuthUser` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/car/checkUser` | `api.app2ApiCarCheckUser` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/car/data` | `api.app2ApiCarData` | carId, keys, query, type | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/car/detail` | `api.app2ApiCarDetail` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/car/func` | `api.app2ApiCarFunc` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/car/location` | `api.app2ApiCarLocation` | ErrorAutoProjectile, carId, loading, mapType, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/car/manual` | `api.app2ApiCarManual` | ErrorAutoProjectile, loading, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/car/perms` | `api.app2ApiCarPerms` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/car/removeUser` | `api.app2ApiCarRemoveUser` | all, carId, sharedPermId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/car/revoke` | `api.app2ApiCarRevoke` | carId, sharePermId, sharedPermId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/car/share/checkPhone` | `api.app2ApiCarShareCheckPhone` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/car/share/func` | `api.app2ApiCarShareFunc` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/car/sharerInfo` | `api.app2ApiCarSharerInfo` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/car/update` | `api.app2ApiCarUpdate` | carId, insuranceCompany, insurancePhone | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/car/users` | `api.app2ApiCarUsers` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/control/auth` | `api.app2ApiControlAuth` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/control/change-pin` | `api.app2ApiControlChangePin` | authCode, carId, newPin, pin | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/control/check-pin` | `api.app2ApiControlCheckPin` | carId, pin, usage | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/control/createPinVerifyCode` | `api.app2ApiControlCreatePinVerifyCode` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/control/execute` | `api.app2ApiControlExecute` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/control/reset-pin` | `api.app2ApiControlResetPin` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/control/set-pin` | `api.app2ApiControlSetPin` | authCode, carId, pin, usage | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/device/check` | `api.app2ApiDeviceCheck` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/device/upload` | `api.app2ApiDeviceUpload` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/file/clear-take-photo` | `api.app2ApiFileClearTakePhoto` | - | micro.cn.com.uni.remotePhoto |
| GET | `/app2/api/file/cloud` | `api.app2ApiFileCloud` | - | micro.cn.com.uni.cloudCar, micro.cn.com.uni.remotePhoto |
| GET | `/app2/api/file/delete` | `api.app2ApiFileDelete` | - | micro.cn.com.uni.cloudCar, micro.cn.com.uni.remotePhoto |
| GET | `/app2/api/file/download` | `api.app2ApiFileDownload` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/file/get-upload-url` | `api.app2ApiFileGetUploadUrl` | - | micro.cn.com.uni.authentication |
| GET | `/app2/api/file/info` | `api.app2ApiFileInfo` | - | micro.cn.com.uni.cloudCar |
| POST | `/app2/api/file/register` | `api.app2ApiFileRegister` | - | micro.cn.com.uni.cloudCar |
| GET | `/app2/api/mall/agent-list` | `api.app2ApiMallAgentList` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/mall/digital/balance` | `api.app2ApiMallDigitalBalance` | carId | micro.cn.com.uni.ushare |
| GET | `/app2/api/mall/digital/balance/app` | `api.app2ApiMallDigitalBalanceApp` | ErrorAutoProjectile, carId, loading, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/mall/digital/goods` | `api.app2ApiMallDigitalGoods` | carId | micro.cn.com.uni.ushare |
| GET | `/app2/api/mall/digital/goods/detail` | `api.app2ApiMallDigitalGoodsDetail` | carId, goodsId, limit, page, vin | micro.cn.com.uni.ushare |
| GET | `/app2/api/mall/digital/orders` | `api.app2ApiMallDigitalOrders` | carId, limit, page, vin | micro.cn.com.uni.ushare |
| GET | `/app2/api/mall/digital/orders/detail` | `api.app2ApiMallDigitalOrdersDetail` | carId, orderId, point, productId, toast, vin | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/mall/getPayInfo` | `api.app2ApiMallGetPayInfo` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/mall/order-cancel` | `api.app2ApiMallOrderCancel` | carId, car_id, orderId, order_id, userId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/oauth2login/token/stageOne` | `api.app2ApiOauth2loginTokenStageOne` | enKeyId, mobile, password, phone, refreshToken | micro.cn.com.uni.cubeScenePro, micro.cn.com.uni.drivingTrack |
| POST | `/app2/api/ocr/recognizeGeneralInvoice` | `api.app2ApiOcrRecognizeGeneralInvoice` | ErrorAutoProjectile, fileName, path, toast | micro.cn.com.uni.authentication |
| GET | `/app2/api/ota/appointment-upgrade` | `api.app2ApiOtaAppointmentUpgrade` | carId | micro.cn.com.uni.remoteUpgrade, micro.cn.com.uni.remoteUpgradeV2 |
| GET | `/app2/api/ota/get-appointment-upgrade-record` | `api.app2ApiOtaGetAppointmentUpgradeRecord` | carId | micro.cn.com.uni.remoteUpgradeV2 |
| GET | `/app2/api/ota/get-order-result` | `api.app2ApiOtaGetOrderResult` | carId | micro.cn.com.uni.remoteUpgrade |
| GET | `/app2/api/ota/get-upgrade-detail` | `api.app2ApiOtaGetUpgradeDetail` | carId, mobile | micro.cn.com.uni.carList, micro.cn.com.uni.remoteUpgrade |
| GET | `/app2/api/pay/resource-list` | `api.app2ApiPayResourceList` | carId, redeemCode | micro.cn.com.uni.remoteAnswer, micro.cn.com.uni.serviceMall |
| POST | `/app2/api/protocol/query-empower-info` | `api.app2ApiProtocolQueryEmpowerInfo` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/qp/star` | `api.app2ApiQpStar` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/realname/bind` | `api.app2ApiRealnameBind` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/rear-bluetooth/bind-bluetooth-key` | `api.app2ApiRearBluetoothBindBluetoothKey` | - | micro.cn.com.uni.keDaKey |
| GET | `/app2/api/resource/detail` | `api.app2ApiResourceDetail` | - | micro.cn.com.uni.cubeScene |
| GET | `/app2/api/resource/list` | `api.app2ApiResourceList` | brandCodes, carId, pubCode | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/security/key` | `api.app2ApiSecurityKey` | carId, pin | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/shop/advertise/query-advertise-list` | `api.app2ApiShopAdvertiseQueryAdvertiseList` | advLocationCode, appCode, carId, salesChannelCode | micro.cn.com.uni.serviceMall, micro.cn.com.uni.skinShop |
| POST | `/app2/api/shop/check-rights-by-codes` | `api.app2ApiShopCheckRightsByCodes` | carId, goodsId, redeemCode, salesChannel, salesChannelCode | micro.cn.com.uni.serviceMall, micro.cn.com.uni.skinShop |
| GET | `/app2/api/shop/get-pay-message` | `api.app2ApiShopGetPayMessage` | app_code, carId, commercial_id, currentPage, cycle_pay_agreement_id, goodsId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/shop/goods-label/get-label-by-condition` | `api.app2ApiShopGoodsLabelGetLabelByCondition` | carId, labelCode, labelType | micro.cn.com.uni.serviceMall, micro.cn.com.uni.skinShop |
| GET | `/app2/api/shop/goods/goods-check-for-app-version` | `api.app2ApiShopGoodsGoodsCheckForAppVersion` | carId, goodsId, orderId, salesChannelCode | micro.cn.com.uni.serviceMall, micro.cn.com.uni.skinShop |
| GET | `/app2/api/shop/list` | `api.app2ApiShopList` | carId, car_id, channelCode, channelName, currentPage, pageSize | micro.cn.com.uni.newUshare, micro.cn.com.uni.serviceMall |
| POST | `/app2/api/shop/order-cancel` | `api.app2ApiShopOrderCancel` | carId, currentPage, goodsId, orderId, pageSize, reason | micro.cn.com.uni.newUshare, micro.cn.com.uni.serviceMall |
| GET | `/app2/api/shop/order-delete` | `api.app2ApiShopOrderDelete` | carId, orderId, reason, userId | micro.cn.com.uni.newUshare, micro.cn.com.uni.serviceMall |
| GET | `/app2/api/shop/order-detail` | `api.app2ApiShopOrderDetail` | carId, currentPage, goodsId, orderId, pageSize, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/shop/order-place` | `api.app2ApiShopOrderPlace` | carId, goodsId, orderId, salesChannelCode | micro.cn.com.uni.newUshare, micro.cn.com.uni.serviceMall |
| GET | `/app2/api/shop/order-search` | `api.app2ApiShopOrderSearch` | carId, channelCode, channelName, currentPage, pageSize | micro.cn.com.uni.newUshare, micro.cn.com.uni.serviceMall |
| GET | `/app2/api/shop/query-goods-detail` | `api.app2ApiShopQueryGoodsDetail` | carId, goodsId, orderId, reason, salesChannelCode | micro.cn.com.uni.newUshare, micro.cn.com.uni.serviceMall |
| GET | `/app2/api/shop/query-goods-list` | `api.app2ApiShopQueryGoodsList` | advLocationCode, appCode, carId, car_id, labelCode, labelType | micro.cn.com.uni.newUshare, micro.cn.com.uni.serviceMall |
| GET | `/app2/api/shop/redeem-code/detail` | `api.app2ApiShopRedeemCodeDetail` | carId, redeemCode, salesChannel, salesChannelCode | micro.cn.com.uni.serviceMall, micro.cn.com.uni.skinShop |
| GET | `/app2/api/shop/rights/app-skin-rights-list` | `api.app2ApiShopRightsAppSkinRightsList` | advLocationCode, appCode, carId, channelCode, channelName, redeemCode | micro.cn.com.uni.serviceMall, micro.cn.com.uni.skinShop |
| POST | `/app2/api/shop/skin/skin-compound` | `api.app2ApiShopSkinSkinCompound` | advLocationCode, appCode, carId | micro.cn.com.uni.serviceMall, micro.cn.com.uni.skinShop |
| GET | `/app2/api/smart-trip/` | `api.app2ApiSmartTrip` | carId, loading | micro.cn.com.uni.oneButtonStartCreate |
| POST | `/app2/api/smart-trip/delete/` | `api.app2ApiSmartTripDelete` | - | micro.cn.com.uni.oneButtonStartCreate |
| POST | `/app2/api/smart-trip/enable-status/` | `api.app2ApiSmartTripEnableStatus` | - | micro.cn.com.uni.oneButtonStartCreate |
| POST | `/app2/api/smart-trip/execute/` | `api.app2ApiSmartTripExecute` | - | micro.cn.com.uni.oneButtonStartCreate |
| GET | `/app2/api/smart-trip/execute/status` | `api.app2ApiSmartTripExecuteStatus` | carId, taskId | micro.cn.com.uni.oneButtonStart, micro.cn.com.uni.oneButtonStartCreate |
| GET | `/app2/api/smart-trip/get-history` | `api.app2ApiSmartTripGetHistory` | carId | micro.cn.com.uni.oneButtonStartCreate |
| GET | `/app2/api/smart-trip/list` | `api.app2ApiSmartTripList` | carId, loading, toast | micro.cn.com.uni.oneButtonStart, micro.cn.com.uni.oneButtonStartCreate |
| GET | `/app2/api/store-lottery/award-list` | `api.app2ApiStoreLotteryAwardList` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/store-lottery/award-record` | `api.app2ApiStoreLotteryAwardRecord` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/store-lottery/draw` | `api.app2ApiStoreLotteryDraw` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/store-lottery/event-award-record` | `api.app2ApiStoreLotteryEventAwardRecord` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/store-lottery/event-list` | `api.app2ApiStoreLotteryEventList` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/store-lottery/get-detail` | `api.app2ApiStoreLotteryGetDetail` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/store-lottery/surplus-times` | `api.app2ApiStoreLotterySurplusTimes` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/store-lottery/whether-add-times` | `api.app2ApiStoreLotteryWhetherAddTimes` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/trajectory/delete` | `api.app2ApiTrajectoryDelete` | carId, endDate, id, protocolCode, sourceName, startDate | micro.cn.com.uni.drivingTrack |
| GET | `/app2/api/trajectory/detail` | `api.app2ApiTrajectoryDetail` | carId, coordType, endTime, id, startTime | micro.cn.com.uni.drivingTrack |
| GET | `/app2/api/trajectory/drive-experience` | `api.app2ApiTrajectoryDriveExperience` | carId | micro.cn.com.uni.drivingTrack |
| GET | `/app2/api/trajectory/enable` | `api.app2ApiTrajectoryEnable` | carId, coordType, id | micro.cn.com.uni.drivingTrack |
| GET | `/app2/api/trajectory/list` | `api.app2ApiTrajectoryList` | carId, coordType, endDate, endTime, id, startDate | micro.cn.com.uni.drivingTrack |
| GET | `/app2/api/trajectory/range-by-date` | `api.app2ApiTrajectoryRangeByDate` | carId, endDate, endTime, id, startDate, startTime | micro.cn.com.uni.drivingTrack |
| POST | `/app2/api/trajectory/status` | `api.app2ApiTrajectoryStatus` | carId, enKeyId, password, phone, refreshToken | micro.cn.com.uni.drivingTrack |
| GET | `/app2/api/user-profile/get-profile` | `api.app2ApiUserProfileGetProfile` | - | micro.cn.com.uni.sentinelMode |
| POST | `/app2/api/user-profile/update-profile` | `api.app2ApiUserProfileUpdateProfile` | - | micro.cn.com.uni.sentinelMode |
| POST | `/app2/api/user/cars` | `api.app2ApiUserCars` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/user/info/by-mobile` | `api.app2ApiUserInfoByMobile` | carId, mobile | micro.cn.com.uni.carList |
| POST | `/app2/api/user/login/code` | `api.app2ApiUserLoginCode` | mobile | micro.cn.com.uni.cubeScenePro, micro.cn.com.uni.drivingTrack |
| GET | `/app2/api/v2/car/authCar` | `api.app2ApiV2CarAuthCar` | carId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/v2/car/delete-history-by-id` | `api.app2ApiV2CarDeleteHistoryById` | carId, sharePermId | micro.cn.com.uni.carList |
| GET | `/app2/api/v2/car/getSharerInfo` | `api.app2ApiV2CarGetSharerInfo` | carId, sharedPermId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/v2/car/perms` | `api.app2ApiV2CarPerms` | carId, sharedPermId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/v2/car/share/func` | `api.app2ApiV2CarShareFunc` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/v2/car/users` | `api.app2ApiV2CarUsers` | carId, type | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/v2/control/preset` | `api.app2ApiV2ControlPreset` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/v2/control/wifi-setting` | `api.app2ApiV2ControlWifiSetting` | carId, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/v2/pin/get-pin-set` | `api.app2ApiV2PinGetPinSet` | carId, mobile, usage | micro.cn.com.uni.carList |
| GET | `/app2/api/v2/pin/update-pin-set` | `api.app2ApiV2PinUpdatePinSet` | - | micro.cn.com.uni.carList |
| POST | `/app2/api/v2/real-name-auth/bind` | `api.app2ApiV2RealNameAuthBind` | loading, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/v2/real-name-auth/check-car` | `api.app2ApiV2RealNameAuthCheckCar` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/v2/real-name-auth/check-ticket` | `api.app2ApiV2RealNameAuthCheckTicket` | istoken | micro.cn.com.uni.authentication |
| GET | `/app2/api/v2/real-name-auth/get-live-result` | `api.app2ApiV2RealNameAuthGetLiveResult` | - | micro.cn.com.uni.authentication |
| POST | `/app2/api/v2/real-name-auth/get-live-type?token=` | `api.app2ApiV2RealNameAuthGetLiveTypeToken` | - | micro.cn.com.uni.authentication |
| GET | `/app2/api/v2/real-name-auth/get-supplement-cert-info` | `api.app2ApiV2RealNameAuthGetSupplementCertInfo` | - | micro.cn.com.uni.authentication |
| GET | `/app2/api/v2/real-name-auth/get-supplement-list` | `api.app2ApiV2RealNameAuthGetSupplementList` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carList |
| GET | `/app2/api/v2/real-name-auth/get-supplement-status` | `api.app2ApiV2RealNameAuthGetSupplementStatus` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/v2/real-name-auth/get-text` | `api.app2ApiV2RealNameAuthGetText` | - | micro.cn.com.uni.authentication |
| POST | `/app2/api/v2/real-name-auth/supplement-real-name` | `api.app2ApiV2RealNameAuthSupplementRealName` | loading, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/v2/real-name-auth/unbind-second-car` | `api.app2ApiV2RealNameAuthUnbindSecondCar` | - | micro.cn.com.uni.authentication |
| POST | `/app2/api/v2/script-card/updateResp` | `api.app2ApiV2ScriptCardUpdateResp` | - | micro.cn.com.uni.cubeScene |
| POST | `/app2/api/v2/script/add` | `api.app2ApiV2ScriptAdd` | carId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/v2/script/addOrUpdate` | `api.app2ApiV2ScriptAddOrUpdate` | - | micro.cn.com.uni.cubeScene |
| POST | `/app2/api/v2/script/addorupdate` | `api.app2ApiV2ScriptAddorupdate` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/v2/script/batchDel` | `api.app2ApiV2ScriptBatchDel` | carId | micro.cn.com.uni.cubeScenePro |
| GET | `/app2/api/v2/script/capacity` | `api.app2ApiV2ScriptCapacity` | carId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/v2/script/cmd/tree` | `api.app2ApiV2ScriptCmdTree` | carId | micro.cn.com.uni.cubeScene, micro.cn.com.uni.cubeScenePro |
| POST | `/app2/api/v2/script/copyFromSys` | `api.app2ApiV2ScriptCopyFromSys` | carId | micro.cn.com.uni.cubeScenePro |
| POST | `/app2/api/v2/script/del` | `api.app2ApiV2ScriptDel` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/v2/script/edit` | `api.app2ApiV2ScriptEdit` | carId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/v2/script/enable` | `api.app2ApiV2ScriptEnable` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/v2/script/event/tree` | `api.app2ApiV2ScriptEventTree` | carId | micro.cn.com.uni.cubeScene, micro.cn.com.uni.cubeScenePro |
| POST | `/app2/api/v2/script/get-describe-model` | `api.app2ApiV2ScriptGetDescribeModel` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/v2/script/myList` | `api.app2ApiV2ScriptMyList` | carId | micro.cn.com.uni.cubeScene, micro.cn.com.uni.cubeScenePro |
| POST | `/app2/api/v2/script/mylist` | `api.app2ApiV2ScriptMylist` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/v2/script/order` | `api.app2ApiV2ScriptOrder` | carId | micro.cn.com.uni.cubeScene, micro.cn.com.uni.cubeScenePro |
| POST | `/app2/api/v2/script/orderby` | `api.app2ApiV2ScriptOrderby` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/v2/script/params` | `api.app2ApiV2ScriptParams` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/v2/script/properties/dynamic/tree` | `api.app2ApiV2ScriptPropertiesDynamicTree` | carId | micro.cn.com.uni.cubeScene, micro.cn.com.uni.cubeScenePro |
| POST | `/app2/api/v2/script/setAuto` | `api.app2ApiV2ScriptSetAuto` | - | micro.cn.com.uni.cubeScenePro |
| GET | `/app2/api/v2/script/specialList` | `api.app2ApiV2ScriptSpecialList` | - | micro.cn.com.uni.cubeScenePro |
| GET | `/app2/api/v2/script/sysList` | `api.app2ApiV2ScriptSysList` | - | micro.cn.com.uni.cubeScenePro |
| POST | `/app2/api/v2/script/update-description` | `api.app2ApiV2ScriptUpdateDescription` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app2/api/v2/script/updateCheck` | `api.app2ApiV2ScriptUpdateCheck` | - | micro.cn.com.uni.cubeScene |
| POST | `/app2/api/v2/script/updateDescription` | `api.app2ApiV2ScriptUpdateDescription` | - | micro.cn.com.uni.cubeScene |
| POST | `/app2/api/v2/script/updateResp` | `api.app2ApiV2ScriptUpdateResp` | - | micro.cn.com.uni.cubeScene |
| POST | `/app2/api/v2/security-guard/add-accredit` | `api.app2ApiV2SecurityGuardAddAccredit` | - | micro.cn.com.uni.securityGuard |
| POST | `/app2/api/v2/security-guard/get-accredit` | `api.app2ApiV2SecurityGuardGetAccredit` | - | micro.cn.com.uni.securityGuard |
| POST | `/app2/api/v2/security-guard/update-accredit` | `api.app2ApiV2SecurityGuardUpdateAccredit` | - | micro.cn.com.uni.securityGuard |
| POST | `/app2/api/v2/security-guard/update-scenario` | `api.app2ApiV2SecurityGuardUpdateScenario` | - | micro.cn.com.uni.securityGuard |
| GET | `/app2/api/v2/security/key` | `api.app2ApiV2SecurityKey` | carId, pin | dist, micro.cn.com.uni.carList |
| POST | `/app2/api/v3/car/auth-car` | `api.app2ApiV3CarAuthCar` | carId | micro.cn.com.uni.carList |
| POST | `/app2/api/v3/car/share/func` | `api.app2ApiV3CarShareFunc` | carId | micro.cn.com.uni.carList |
| GET | `/app2/api/v3/car/share/limit` | `api.app2ApiV3CarShareLimit` | all, carId, sharedPermId | micro.cn.com.uni.carList |
| POST | `/app2/api/v3/control/change-pin` | `api.app2ApiV3ControlChangePin` | usage | micro.cn.com.uni.carList |
| POST | `/app2/api/v3/optimized/user/cars-search` | `api.app2ApiV3OptimizedUserCarsSearch` | brandCodes, carId, pubCode | micro.cn.com.uni.carList |
| GET | `/app2/api/v3/real-name-auth/filedown/` | `api.app2ApiV3RealNameAuthFiledown` | - | dist |
| GET | `/app2/api/v3/real-name-auth/getLiveRes` | `api.app2ApiV3RealNameAuthGetLiveRes` | - | dist |
| POST | `/app2/api/v3/real-name-auth/getLivingCheckUrl?token=` | `api.app2ApiV3RealNameAuthGetLivingCheckUrlToken` | - | dist |
| GET | `/app2/api/v3/real-name-auth/getProtocol` | `api.app2ApiV3RealNameAuthGetProtocol` | - | dist |
| GET | `/app2/api/v3/real-name-auth/getRealNameRecord` | `api.app2ApiV3RealNameAuthGetRealNameRecord` | - | dist |
| GET | `/app2/api/v3/real-name-auth/vinCheck` | `api.app2ApiV3RealNameAuthVinCheck` | - | dist |
| GET | `/app2/api/v3/real-name-auth/vinCheckSecondHand` | `api.app2ApiV3RealNameAuthVinCheckSecondHand` | - | dist |
| GET | `/app2/api/v3/user/cars-by-brand-codes` | `api.app2ApiV3UserCarsByBrandCodes` | ErrorAutoProjectile, brandCode, brandCodes, enKeyId, loading, password | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app2/api/v3/user/cars-by-brand-codes-paged` | `api.app2ApiV3UserCarsByBrandCodesPaged` | brandCodes | micro.cn.com.uni.carList |
| POST | `/app2/api/v5/control/get-pin-expiration` | `api.app2ApiV5ControlGetPinExpiration` | - | micro.cn.com.uni.carList |
| GET | `/app2/api/v5/control/set-pin-expiration` | `api.app2ApiV5ControlSetPinExpiration` | carId | micro.cn.com.uni.carList |
| POST | `/appauth/api/v2/user/sercret-login-solid` | `api.appauthApiV2UserSercretLoginSolid` | carId, enKeyId, mobile, password, phone, refreshToken | micro.cn.com.uni.cubeScenePro, micro.cn.com.uni.drivingTrack |
| POST | `/appserver/api/appLog/recordAppLogWithToken` | `api.appserverApiAppLogRecordAppLogWithToken` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/appResource/get3dCarResource` | `api.appserverApiAppResourceGet3dCarResource` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/appResource/getExchangeCodeAllowance` | `api.appserverApiAppResourceGetExchangeCodeAllowance` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/appShare/create` | `api.appserverApiAppShareCreate` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/car/addDemoCar` | `api.appserverApiCarAddDemoCar` | loading | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/car/checkPin` | `api.appserverApiCarCheckPin` | ErrorAutoProjectile, carId, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/car/findPin` | `api.appserverApiCarFindPin` | authCode, carId, cerCode, cerType | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/car/getFreeProduct` | `api.appserverApiCarGetFreeProduct` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/appserver/api/car/getOilTypeList` | `api.appserverApiCarGetOilTypeList` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/car/isCorrectPin` | `api.appserverApiCarIsCorrectPin` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/car/sendActiveSMS` | `api.appserverApiCarSendActiveSMS` | carId, loading | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/car/setPin` | `api.appserverApiCarSetPin` | authCode, carId, password, pin, type | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/carDriveInfoCount/geCarDriveInfoByUser` | `api.appserverApiCarDriveInfoCountGeCarDriveInfoByUser` | ErrorAutoProjectile, carId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/appserver/api/carDriveInfoCount/setDrivingHistroyClose` | `api.appserverApiCarDriveInfoCountSetDrivingHistroyClose` | vin | micro.cn.com.uni.carList |
| POST | `/appserver/api/carDriveInfoCount/setDrivingHistroyCloseWithPin` | `api.appserverApiCarDriveInfoCountSetDrivingHistroyCloseWithPin` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/carSeries/getCarSeriesByParentsId` | `api.appserverApiCarSeriesGetCarSeriesByParentsId` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/carSeries/getFileSource` | `api.appserverApiCarSeriesGetFileSource` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/carSeries/getRootCarSeries` | `api.appserverApiCarSeriesGetRootCarSeries` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/carcheck/getAllCheckItem` | `api.appserverApiCarcheckGetAllCheckItem` | ErrorAutoProjectile, carId, loading | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/carcheck/getCheckResult` | `api.appserverApiCarcheckGetCheckResult` | carId, loading | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/cardata/getCarLocation` | `api.appserverApiCardataGetCarLocation` | ErrorAutoProjectile, carId, loading, mapType, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/cardata/getRankPercentByMileage` | `api.appserverApiCardataGetRankPercentByMileage` | ErrorAutoProjectile, histroyDate, mileage | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/cardata/historyTrackDetail` | `api.appserverApiCardataHistoryTrackDetail` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/config/getBaseConfig` | `api.appserverApiConfigGetBaseConfig` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/appserver/api/dealer/getCities` | `api.appserverApiDealerGetCities` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/destination/create` | `api.appserverApiDestinationCreate` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/destination/weChatShared` | `api.appserverApiDestinationWeChatShared` | ErrorAutoProjectile, destId, friendId, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/device/getDeviceInfoByVin` | `api.appserverApiDeviceGetDeviceInfoByVin` | deviceType, loading, toast, vin | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/device/getDeviceListByCarId` | `api.appserverApiDeviceGetDeviceListByCarId` | ErrorAutoProjectile, carId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/device/getDeviceListByCarIdWithHu` | `api.appserverApiDeviceGetDeviceListByCarIdWithHu` | ErrorAutoProjectile, carId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/appserver/api/device/getEnCodeTerminalWifiSetting` | `api.appserverApiDeviceGetEnCodeTerminalWifiSetting` | carId, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/device/getTerminalWifiSetting` | `api.appserverApiDeviceGetTerminalWifiSetting` | carId, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/device/unbind` | `api.appserverApiDeviceUnbind` | authCode, carId, phone, tuid | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/fence/cancelFenceNew` | `api.appserverApiFenceCancelFenceNew` | ErrorAutoProjectile, carId, fenceId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/fence/getFencelist` | `api.appserverApiFenceGetFencelist` | ErrorAutoProjectile, carId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/fence/setFenceNew` | `api.appserverApiFenceSetFenceNew` | ErrorAutoProjectile, carId, fenceId, fenceName | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/file/deleteByUserIdAndCarId` | `api.appserverApiFileDeleteByUserIdAndCarId` | - | micro.cn.com.uni.remotePhoto |
| POST | `/appserver/api/file/getMediaFilesByTaskId` | `api.appserverApiFileGetMediaFilesByTaskId` | - | micro.cn.com.uni.remotePhoto |
| POST | `/appserver/api/file/getMediaFilesByUserIdAndCarId` | `api.appserverApiFileGetMediaFilesByUserIdAndCarId` | - | micro.cn.com.uni.remotePhoto |
| POST | `/appserver/api/file/removeFileByRecordIds` | `api.appserverApiFileRemoveFileByRecordIds` | - | micro.cn.com.uni.remotePhoto |
| POST | `/appserver/api/free/getTopUser` | `api.appserverApiFreeGetTopUser` | loading | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/appserver/api/huservice/deleteOrder` | `api.appserverApiHuserviceDeleteOrder` | carId, orderId, toast, userId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/appserver/api/huservice/orderDetails` | `api.appserverApiHuserviceOrderDetails` | carId, orderId, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/huservice/purchaseGoods` | `api.appserverApiHuservicePurchaseGoods` | carId, point, productId, vin | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/huservice/queryPointBalance` | `api.appserverApiHuserviceQueryPointBalance` | carId, dealer, productId, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/im/userAdd` | `api.appserverApiImUserAdd` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/index/getCarData` | `api.appserverApiIndexGetCarData` | ErrorAutoProjectile, carId, loading | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/information/deleteInfoByTime` | `api.appserverApiInformationDeleteInfoByTime` | actionType, endTime, infoTrackId, infoTypeFullPath, logId, readStatus | micro.cn.com.uni.carMessage |
| POST | `/appserver/api/information/deleteInfoByTrackIds` | `api.appserverApiInformationDeleteInfoByTrackIds` | actionType, endTime, infoTrackId, limit, page, readStatus | micro.cn.com.uni.carMessage |
| GET | `/appserver/api/information/getAllLatestInfo` | `api.appserverApiInformationGetAllLatestInfo` | actionType, endTime, infoTypeFullPath, startTime | micro.cn.com.uni.carMessage |
| POST | `/appserver/api/information/getUnReadInfoNumber` | `api.appserverApiInformationGetUnReadInfoNumber` | actionType, carId, loading | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/information/pageReceiverInfo` | `api.appserverApiInformationPageReceiverInfo` | actionType, endTime, infoTypeFullPath, limit, page, startTime | micro.cn.com.uni.carMessage |
| POST | `/appserver/api/information/updateInformationStatus` | `api.appserverApiInformationUpdateInformationStatus` | actionType, endTime, infoTrackId, infoTypeFullPath, readStatus, startTime | micro.cn.com.uni.carMessage |
| GET | `/appserver/api/information/updateReadStatusByTime` | `api.appserverApiInformationUpdateReadStatusByTime` | actionType, endTime, infoTypeFullPath, startTime | micro.cn.com.uni.carMessage |
| POST | `/appserver/api/insurance/getList` | `api.appserverApiInsuranceGetList` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/intelligence/getAnswerNew` | `api.appserverApiIntelligenceGetAnswerNew` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/intelligence/getEvaluation` | `api.appserverApiIntelligenceGetEvaluation` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/appserver/api/intelligence/getIncallData` | `api.appserverApiIntelligenceGetIncallData` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/intelligence/getNoAnswer` | `api.appserverApiIntelligenceGetNoAnswer` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/appserver/api/intelligence/xiaoanHomePageCollocation` | `api.appserverApiIntelligenceXiaoanHomePageCollocation` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/jd/activeAndBindDevice` | `api.appserverApiJdActiveAndBindDevice` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/maintenance/delete` | `api.appserverApiMaintenanceDelete` | maintenanceId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/manual/getAllManualNew` | `api.appserverApiManualGetAllManualNew` | ErrorAutoProjectile, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/manual/getMyManualNew` | `api.appserverApiManualGetMyManualNew` | ErrorAutoProjectile, loading, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/oauth/wt/getBindStaus` | `api.appserverApiOauthWtGetBindStaus` | ErrorAutoProjectile, appCode, toast, token | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/ota/clients/cancelOrderUpgrade` | `api.appserverApiOtaClientsCancelOrderUpgrade` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/ota/clients/editOrderUpgradeTime` | `api.appserverApiOtaClientsEditOrderUpgradeTime` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/ota/clients/getLatestOrderHistoryRecord` | `api.appserverApiOtaClientsGetLatestOrderHistoryRecord` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/ota/clients/getOrderUpgrade` | `api.appserverApiOtaClientsGetOrderUpgrade` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/ota/clients/getRemoteUpgradeList` | `api.appserverApiOtaClientsGetRemoteUpgradeList` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/ota/clients/getUpgradeInfo` | `api.appserverApiOtaClientsGetUpgradeInfo` | loading, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/ota/clients/immediateInstall` | `api.appserverApiOtaClientsImmediateInstall` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/ota/clients/orderUpgrade` | `api.appserverApiOtaClientsOrderUpgrade` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/rank/getRankList` | `api.appserverApiRankGetRankList` | loading | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/share/createShare` | `api.appserverApiShareCreateShare` | ErrorAutoProjectile, carId, histroyDate, routerPermittion | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/sms/getImageCode` | `api.appserverApiSmsGetImageCode` | ErrorAutoProjectile | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/sms/sendVerifyCodeWithImage` | `api.appserverApiSmsSendVerifyCodeWithImage` | ErrorAutoProjectile, imageCode, imageId, mobile, usage | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/third/getBindingStatus` | `api.appserverApiThirdGetBindingStatus` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/third/thirdAcountUnbind` | `api.appserverApiThirdThirdAcountUnbind` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/appserver/api/user/checkCar` | `api.appserverApiUserCheckCar` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/user/checkPhone` | `api.appserverApiUserCheckPhone` | loading, mobile, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/user/createStepOne` | `api.appserverApiUserCreateStepOne` | authCode, mobile | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/user/createStepTwo` | `api.appserverApiUserCreateStepTwo` | mobile, password | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/user/createStepTwoSecret` | `api.appserverApiUserCreateStepTwoSecret` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/user/deleteBindCarList` | `api.appserverApiUserDeleteBindCarList` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/user/findPassword` | `api.appserverApiUserFindPassword` | ErrorAutoProjectile, authCode, password, phone | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/user/findPasswordStepOne` | `api.appserverApiUserFindPasswordStepOne` | authCode, mobile | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/user/findPasswordStepTwo` | `api.appserverApiUserFindPasswordStepTwo` | authCode, mobile, password | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/user/findPasswordStepTwoSecret` | `api.appserverApiUserFindPasswordStepTwoSecret` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/user/getBindCarList` | `api.appserverApiUserGetBindCarList` | ErrorAutoProjectile, loading, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/user/getUserInfoByToken` | `api.appserverApiUserGetUserInfoByToken` | - | DevApp |
| POST | `/appserver/api/user/unbindCar` | `api.appserverApiUserUnbindCar` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/user/updatePasswordBytoken` | `api.appserverApiUserUpdatePasswordBytoken` | newPassword, password | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/user/updatePhone` | `api.appserverApiUserUpdatePhone` | checkNum, newPhoneNum, password, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/violation/getCarWarn` | `api.appserverApiViolationGetCarWarn` | cityid, enginenumber, framenumber, platenum | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/violation/getCarWarnByAuth` | `api.appserverApiViolationGetCarWarnByAuth` | authcode, carid, cityid | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/appserver/api/violation/getCityList` | `api.appserverApiViolationGetCityList` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `app2/api/resource/list` | `api.app2ApiResourceList` | carId, loading, pubCode, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `app2/api/v2/car/users-history` | `api.app2ApiV2CarUsersHistory` | all, carId, sharePermId, sharedPermId | micro.cn.com.uni.carList |
| POST | `appserver/api/cardata/getAllCarPreSettingOptions` | `api.appserverApiCardataGetAllCarPreSettingOptions` | carId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `appserver/api/cardata/setAllCarPreSettingOptions` | `api.appserverApiCardataSetAllCarPreSettingOptions` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `appserver/api/file/getMediaFilesByTaskId` | `api.appserverApiFileGetMediaFilesByTaskId` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `appserver/api/file/getMediaFilesByUserIdAndCarId` | `api.appserverApiFileGetMediaFilesByUserIdAndCarId` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `appserver/api/file/removeFileByRecordIds` | `api.appserverApiFileRemoveFileByRecordIds` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `appserver/api/help/list` | `api.appserverApiHelpList` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `appserver/api/intelligence/getAppLnkByCarId` | `api.appserverApiIntelligenceGetAppLnkByCarId` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `appserver/api/user/renewalToken` | `api.appserverApiUserRenewalToken` | token | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `appserver/api/weather/getWeather` | `api.appserverApiWeatherGetWeather` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |

## app

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| GET | `/app/api/1.0/server/host?loginName=` | `api.appApi10ServerHostLoginName` | ErrorAutoProjectile, loading, toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |

## appService

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| POST | `/appService/btKey/bindCar` | `api.appserviceBtKeyBindCar` | - | DevApp |
| POST | `/appService/btKey/getCheckCode` | `api.appserviceBtKeyGetCheckCode` | - | DevApp |
| POST | `/appService/btKey/getSN` | `api.appserviceBtKeyGetSN` | - | DevApp |
| POST | `/appService/btKey/syncUser` | `api.appserviceBtKeySyncUser` | - | DevApp |
| POST | `/appService/face/getAllUser` | `api.appserviceFaceGetAllUser` | - | DevApp |

## cac

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| POST | `/cac/api/v1/oauth2/refresh_token` | `api.cacApiV1Oauth2RefreshToken` | - | DevApp |
| GET | `/cac/api/v1/oauth2/refresh_token?client_id=bce34639784c4b159e7ebeda9a5d13bb&refresh_token=` | `api.cacApiV1Oauth2RefreshTokenClientIdBce34639784c4b159e7ebeda9a5d13bbRefreshToken` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |

## content-api

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| GET | `/app-apigw/content-api/api/v1/protocol/query-protocol-empower-info` | `api.appApigwContentApiApiV1ProtocolQueryProtocolEmpowerInfo` | carId, cycle_pay_agreement_id, endDate, id, protocolCode, sourceName | micro.cn.com.uni.drivingTrack, micro.cn.com.uni.newUshare |

## dg

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| POST | `/dg/app/api/check/details` | `api.dgAppApiCheckDetails` | carId, checkId | micro.cn.com.uni.cartestNew |
| POST | `/dg/app/api/check/list` | `api.dgAppApiCheckList` | carId, checkId | micro.cn.com.uni.cartestNew |
| GET | `/dg/app/api/check/pressure-health` | `api.dgAppApiCheckPressureHealth` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/dg/app/api/check/result` | `api.dgAppApiCheckResult` | carId, loading | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |

## driverCenter

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| POST | `/driverCenter/etc/app/api/getCmdResult` | `api.drivercenterEtcAppApiGetCmdResult` | - | DevApp |
| POST | `/driverCenter/etc/app/api/queryEtcShowFlag` | `api.drivercenterEtcAppApiQueryEtcShowFlag` | vin | micro.cn.com.uni.carList |
| GET | `/driverCenter/etc/app/api/queryEtcStatus` | `api.drivercenterEtcAppApiQueryEtcStatus` | cmdType, userToken, vin | micro.cn.com.uni.carList |
| POST | `/driverCenter/etc/app/api/sendMsgVersionTwo` | `api.drivercenterEtcAppApiSendMsgVersionTwo` | - | DevApp |
| POST | `/driverCenter/etc/app/api/signVersionTwo` | `api.drivercenterEtcAppApiSignVersionTwo` | - | DevApp |
| POST | `/driverCenter/etc/app/api/smsCode` | `api.drivercenterEtcAppApiSmsCode` | - | DevApp |
| POST | `/driverCenter/etc/app/api/submitOrder` | `api.drivercenterEtcAppApiSubmitOrder` | - | DevApp |
| POST | `/driverCenter/etc/credential/getCredentialInfo` | `api.drivercenterEtcCredentialGetCredentialInfo` | - | DevApp |
| POST | `/driverCenter/etc/credential/save` | `api.drivercenterEtcCredentialSave` | - | DevApp |
| POST | `/driverCenter/etc/uploadImg` | `api.drivercenterEtcUploadImg` | - | DevApp |

## fmto

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| GET | `/app-apigw/fmto/api/v3.1/maintain/app/carConfig` | `api.appApigwFmtoApiV31MaintainAppCarConfig` | appVersion, carId, vin | micro.cn.com.uni.maintainNew |
| GET | `/app-apigw/fmto/api/v3.1/maintain/check` | `api.appApigwFmtoApiV31MaintainCheck` | itemCode, vin | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app-apigw/fmto/api/v3.1/maintain/item` | `api.appApigwFmtoApiV31MaintainItem` | itemCode, vin | micro.cn.com.uni.maintainNew |
| GET | `/app-apigw/fmto/api/v3.1/maintain/manual` | `api.appApigwFmtoApiV31MaintainManual` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/app-apigw/fmto/api/v3.1/maintain/records/create` | `api.appApigwFmtoApiV31MaintainRecordsCreate` | appVersion, carId, token, vin | micro.cn.com.uni.maintainNew |
| POST | `/app-apigw/fmto/api/v3.1/maintain/records/update` | `api.appApigwFmtoApiV31MaintainRecordsUpdate` | appVersion, carId, token, vin | micro.cn.com.uni.maintainNew |

## mt

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| POST | `/mt/uc/api/maintenance/delete` | `api.mtUcApiMaintenanceDelete` | appVersion, carId, currentPage, historyId, pageSize, xGlobalId | micro.cn.com.uni.maintainNew |
| GET | `/mt/uc/api/maintenance/history` | `api.mtUcApiMaintenanceHistory` | carId, currentPage, pageSize, vin, xGlobalId | micro.cn.com.uni.maintainNew |
| GET | `/mt/uc/api/maintenance/next` | `api.mtUcApiMaintenanceNext` | appVersion, carId | micro.cn.com.uni.maintainNew |
| GET | `/mt/uc/api/maintenance/selectInitItem` | `api.mtUcApiMaintenanceSelectInitItem` | appVersion, carId, historyId | micro.cn.com.uni.maintainNew |
| GET | `/mt/uc/api/trade/date` | `api.mtUcApiTradeDate` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/mt/uc/api/trade/dealer/adviser` | `api.mtUcApiTradeDealerAdviser` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/mt/uc/api/trade/dealer/list` | `api.mtUcApiTradeDealerList` | appVersion, carId | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/mt/uc/api/trade/list` | `api.mtUcApiTradeList` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/mt/uc/api/trade/lock` | `api.mtUcApiTradeLock` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/mt/uc/api/trade/order` | `api.mtUcApiTradeOrder` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/mt/uc/api/trade/order/cancel` | `api.mtUcApiTradeOrderCancel` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/mt/uc/api/trade/order/detail` | `api.mtUcApiTradeOrderDetail` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/mt/uc/api/trade/order/list` | `api.mtUcApiTradeOrderList` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/mt/uc/api/trade/time` | `api.mtUcApiTradeTime` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |

## oauth

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| POST | `/oauth/api/tencent_aic/cancelQrCodeOauth` | `api.oauthApiTencentAicCancelQrCodeOauth` | qrcodeId | micro.cn.com.uni.tencentCar |
| POST | `/oauth/api/tencent_aic/confirmLogin` | `api.oauthApiTencentAicConfirmLogin` | ErrorAutoProjectile, appCode, qrcodeId, toast, token | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/oauth/token` | `api.oauthToken` | client_id, client_secret, grant_type | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |

## open

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| POST | `/open/api/v2/car/control/notify_nav` | `api.openApiV2CarControlNotifyNav` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |

## openService

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| POST | `/openService/oscarcontrol/car/api/V2/carControl` | `api.openserviceOscarcontrolCarApiV2CarControl` | - | micro.cn.com.uni.carList |
| GET | `/openService/oscarcontrol/car/api/V2/getTaskIdResult` | `api.openserviceOscarcontrolCarApiV2GetTaskIdResult` | - | micro.cn.com.uni.carList |
| GET | `/openService/oscarcontrol/car/api/car-condition-map/query` | `api.openserviceOscarcontrolCarApiCarConditionMapQuery` | cmdType, userToken, vin | micro.cn.com.uni.carList |

## orchestrate

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| GET | `/app-apigw/orchestrate/api/smart-trip/vehicle/v1.0/list` | `api.appApigwOrchestrateApiSmartTripVehicleV10List` | carId, loading | micro.cn.com.uni.oneButtonStart |

## ota

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| POST | `/ota/api/clients/apk/info` | `api.otaApiClientsApkInfo` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/ota/api/clients/apk/versionFeature` | `api.otaApiClientsApkVersionFeature` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/ota/api/clients/apps/download` | `api.otaApiClientsAppsDownload` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/ota/api/clients/apps/modules` | `api.otaApiClientsAppsModules` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/ota/api/clients/apps/validate` | `api.otaApiClientsAppsValidate` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/ota/api/clients/modules/download` | `api.otaApiClientsModulesDownload` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |

## pages

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| POST | `/pages/index/index` | `api.pagesIndexIndex` | - | dist |
| POST | `/pages/modules/` | `api.pagesModules` | - | dist |
| POST | `/pages/modules/certificationLog/index` | `api.pagesModulesCertificationLogIndex` | - | dist |
| POST | `/pages/modules/commonProblem/index` | `api.pagesModulesCommonProblemIndex` | - | dist |
| POST | `/pages/modules/companyCompleteInfo/index` | `api.pagesModulesCompanyCompleteInfoIndex` | - | dist |
| POST | `/pages/modules/completeInfo/index` | `api.pagesModulesCompleteInfoIndex` | - | dist |
| POST | `/pages/modules/infoAudition/index?num=` | `api.pagesModulesInfoAuditionIndexNum` | - | dist |
| POST | `/pages/modules/personCertification/index` | `api.pagesModulesPersonCertificationIndex` | - | dist |
| POST | `/pages/modules/signAgreement/index` | `api.pagesModulesSignAgreementIndex` | - | dist |
| POST | `/pages/modules/signAgreement/signCanvas/index` | `api.pagesModulesSignAgreementSignCanvasIndex` | - | dist |

## shop

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| POST | `/app-apigw/shop/api/v1/app/pay/cycle-pay/agreement-apply` | `api.appApigwShopApiV1AppPayCyclePayAgreementApply` | app_code, commercial_id | micro.cn.com.uni.newUshare, micro.cn.com.uni.serviceMall |
| GET | `/app-apigw/shop/api/v1/app/pay/cycle-pay/check-agreement-condition` | `api.appApigwShopApiV1AppPayCyclePayCheckAgreementCondition` | - | micro.cn.com.uni.newUshare, micro.cn.com.uni.serviceMall |
| GET | `/app-apigw/shop/api/v1/app/pay/cycle-pay/query-agreement-detail` | `api.appApigwShopApiV1AppPayCyclePayQueryAgreementDetail` | cycle_pay_agreement_id, user_id | micro.cn.com.uni.newUshare, micro.cn.com.uni.serviceMall |
| GET | `/app-apigw/shop/api/v1/app/pay/cycle-pay/query-agreement-list` | `api.appApigwShopApiV1AppPayCyclePayQueryAgreementList` | carId | micro.cn.com.uni.newUshare |
| POST | `/app-apigw/shop/api/v1/app/pay/cycle-pay/un-agreement-apply` | `api.appApigwShopApiV1AppPayCyclePayUnAgreementApply` | car_id, page_num, page_size, user_id | micro.cn.com.uni.newUshare |
| GET | `/app-apigw/shop/api/v1/app/pay/query-pay-method-by-commercial` | `api.appApigwShopApiV1AppPayQueryPayMethodByCommercial` | app_code, carId, commercial_id, redeemCode | micro.cn.com.uni.newUshare, micro.cn.com.uni.serviceMall |
| GET | `/app-apigw/shop/api/v1/app/redeem-code/consume` | `api.appApigwShopApiV1AppRedeemCodeConsume` | carId, redeemCode, salesChannel | micro.cn.com.uni.serviceMall, micro.cn.com.uni.skinShop |
| POST | `/app-apigw/shop/api/v1/app/rights/carrier-data/balance-list` | `api.appApigwShopApiV1AppRightsCarrierDataBalanceList` | carId, car_id | micro.cn.com.uni.newUshare, micro.cn.com.uni.serviceMall |

## vot-api-server

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| POST | `/app-apigw/vot-api-server/api/product/getProtocolTypeByCarId` | `api.appApigwVotApiServerApiProductGetProtocolTypeByCarId` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| POST | `/app-apigw/vot-api-server/api/v1/logHistory/cmdLogPage` | `api.appApigwVotApiServerApiV1LogHistoryCmdLogPage` | - | micro.cn.com.uni.controlHistory |

## vot-connect-conf-center

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| POST | `/app-apigw/vot-connect-conf-center/api/device/appGetCarConfFunc` | `api.appApigwVotConnectConfCenterApiDeviceAppGetCarConfFunc` | carId, keys | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |

## vot-vrtm-car-condition

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| GET | `/app-apigw/vot-vrtm-car-condition/api/car/condition/latest/get` | `api.appApigwVotVrtmCarConditionApiCarConditionLatestGet` | carId, keys, query, type | micro.cn.com.uni.carList, micro.cn.com.uni.oneButtonStartCreate |

## wiki

| 方法 | 路径 | 客户端方法 | 参数 | 来源微应用 |
| --- | --- | --- | --- | --- |
| GET | `/wiki/uc/api/admin/collection/list` | `api.wikiUcApiAdminCollectionList` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/wiki/uc/api/block` | `api.wikiUcApiBlock` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/wiki/uc/api/block?name=protocol` | `api.wikiUcApiBlockNameProtocol` | toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/wiki/uc/api/thread/view` | `api.wikiUcApiThreadView` | - | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
| GET | `/wiki/uc/api/thread/view?tid=` | `api.wikiUcApiThreadViewTid` | toast | micro.cn.com.uni.authentication, micro.cn.com.uni.carAPA |
