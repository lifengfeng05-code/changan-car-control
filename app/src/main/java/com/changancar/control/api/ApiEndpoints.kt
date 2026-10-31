package com.changancar.control.api

/**
 * 接口路径常量 —— 自动生成，勿手改。
 *
 * 来源：官方 APK 全部 JS 业务代码里 `url:"..."` 调用点扫描（34 个微应用 + 主包 dist）。
 * 重新生成：python tools/gen_kotlin_endpoints.py tools/api_inventory.json
 *
 * 用法：CarApiClient 里直接 EnvConfig.url(ApiEndpoints.Control.EXECUTE)
 */
object ApiEndpoints {

    /** path → HTTP 方法（默认 POST，与原 oldAxios 一致） */
    val METHODS: Map<String, String> = mapOf(
        "/appserver/AI/getAnswer" to "POST",
        "/appserver/AI/getHotQuestion" to "POST",
        "/appserver/AI/getTucaoContentType" to "POST",
        "/app2/api/actives/isInvolevdActivity" to "GET",
        "/app2/api/ad/" to "POST",
        "/appserver/api/appLog/recordAppLogWithToken" to "POST",
        "/appserver/api/appResource/get3dCarResource" to "POST",
        "/appserver/api/appResource/getExchangeCodeAllowance" to "POST",
        "/appService/btKey/bindCar" to "POST",
        "/appService/btKey/getCheckCode" to "POST",
        "/appService/btKey/getSN" to "POST",
        "/appService/btKey/syncUser" to "POST",
        "/appService/face/getAllUser" to "POST",
        "/appserver/api/appShare/create" to "POST",
        "/app2/api/bluetooth/auth_code" to "POST",
        "/app2/api/bluetooth/check_code" to "POST",
        "/cac/api/v1/oauth2/refresh_token" to "POST",
        "/cac/api/v1/oauth2/refresh_token" to "GET",
        "/api/car/control" to "POST",
        "/api/car/controlAuth" to "POST",
        "/api/car/getControlInfo" to "POST",
        "/api/car/getControlInfoByTaskId" to "POST",
        "/api/car/getControlStatus" to "POST",
        "/api/car/getRemainWakeupTimes" to "POST",
        "/api/car/shareDigitaKey" to "POST",
        "/api/car/wakeupTu" to "POST",
        "/api/v2/car/get-detail-by-vin" to "GET",
        "/app2/api/car/authUser" to "POST",
        "/app2/api/car/checkUser" to "POST",
        "/app2/api/car/data" to "GET",
        "/app2/api/car/detail" to "GET",
        "/app2/api/car/func" to "GET",
        "/app2/api/car/location" to "GET",
        "/app2/api/car/manual" to "GET",
        "/app2/api/car/perms" to "GET",
        "/app2/api/car/removeUser" to "GET",
        "/app2/api/car/revoke" to "POST",
        "/app2/api/car/share/checkPhone" to "POST",
        "/app2/api/car/share/func" to "GET",
        "/app2/api/car/sharerInfo" to "GET",
        "/app2/api/car/update" to "GET",
        "/app2/api/car/users" to "GET",
        "/app2/api/v2/car/authCar" to "GET",
        "/app2/api/v2/car/delete-history-by-id" to "GET",
        "/app2/api/v2/car/getSharerInfo" to "GET",
        "/app2/api/v2/car/perms" to "GET",
        "/app2/api/v2/car/share/func" to "GET",
        "/app2/api/v2/car/users" to "GET",
        "/app2/api/v3/car/auth-car" to "POST",
        "/app2/api/v3/car/share/func" to "POST",
        "/app2/api/v3/car/share/limit" to "GET",
        "/appserver/api/car/addDemoCar" to "POST",
        "/appserver/api/car/checkPin" to "POST",
        "/appserver/api/car/findPin" to "POST",
        "/appserver/api/car/getFreeProduct" to "POST",
        "/appserver/api/car/getOilTypeList" to "GET",
        "/appserver/api/car/isCorrectPin" to "POST",
        "/appserver/api/car/sendActiveSMS" to "POST",
        "/appserver/api/car/setPin" to "POST",
        "/app2/api/car-report/car-energy-trend" to "GET",
        "/app2/api/car-report/car-report-day" to "GET",
        "/app2/api/car-report/car-report-month" to "GET",
        "/app2/api/car-report/get-status" to "GET",
        "/app2/api/car-report/getCarUseReportMonth" to "GET",
        "/app2/api/car-report/mileage-rank-like" to "GET",
        "/app2/api/car-report/mileage-rank-list" to "GET",
        "/app2/api/car-report/mileage-rank-my" to "GET",
        "/appserver/api/carDriveInfoCount/geCarDriveInfoByUser" to "POST",
        "/appserver/api/carDriveInfoCount/setDrivingHistroyClose" to "GET",
        "/appserver/api/carDriveInfoCount/setDrivingHistroyCloseWithPin" to "POST",
        "/appserver/api/carSeries/getCarSeriesByParentsId" to "POST",
        "/appserver/api/carSeries/getFileSource" to "POST",
        "/appserver/api/carSeries/getRootCarSeries" to "POST",
        "/appserver/api/carcheck/getAllCheckItem" to "POST",
        "/appserver/api/carcheck/getCheckResult" to "POST",
        "/appserver/api/cardata/getCarLocation" to "POST",
        "/appserver/api/cardata/getRankPercentByMileage" to "POST",
        "/appserver/api/cardata/historyTrackDetail" to "POST",
        "/appserver/api/config/getBaseConfig" to "POST",
        "/app-apigw/content-api/api/v1/protocol/query-protocol-empower-info" to "GET",
        "/app2/api/control/auth" to "POST",
        "/app2/api/control/change-pin" to "POST",
        "/app2/api/control/check-pin" to "POST",
        "/app2/api/control/createPinVerifyCode" to "POST",
        "/app2/api/control/execute" to "POST",
        "/app2/api/control/reset-pin" to "POST",
        "/app2/api/control/set-pin" to "POST",
        "/app2/api/v2/control/preset" to "POST",
        "/app2/api/v2/control/wifi-setting" to "GET",
        "/app2/api/v3/control/change-pin" to "POST",
        "/app2/api/v5/control/get-pin-expiration" to "POST",
        "/app2/api/v5/control/set-pin-expiration" to "GET",
        "/appserver/api/dealer/getCities" to "GET",
        "/appserver/api/destination/create" to "POST",
        "/appserver/api/destination/weChatShared" to "POST",
        "/api/device/getOtaUpgradeProcess" to "POST",
        "/api/device/getTboxUpdatePackage" to "POST",
        "/api/device/getUpdatePackage" to "POST",
        "/api/device/tboxUpdatePackageDownload" to "POST",
        "/api/device/tboxUpdatePackageInstall" to "POST",
        "/api/device/updatePackageInstall" to "POST",
        "/app2/api/device/check" to "GET",
        "/app2/api/device/upload" to "POST",
        "/appserver/api/device/getDeviceInfoByVin" to "POST",
        "/appserver/api/device/getDeviceListByCarId" to "POST",
        "/appserver/api/device/getDeviceListByCarIdWithHu" to "POST",
        "/appserver/api/device/getEnCodeTerminalWifiSetting" to "GET",
        "/appserver/api/device/getTerminalWifiSetting" to "POST",
        "/appserver/api/device/unbind" to "POST",
        "/dg/app/api/check/details" to "POST",
        "/dg/app/api/check/list" to "POST",
        "/dg/app/api/check/pressure-health" to "GET",
        "/dg/app/api/check/result" to "POST",
        "/driverCenter/etc/app/api/getCmdResult" to "POST",
        "/driverCenter/etc/app/api/queryEtcShowFlag" to "POST",
        "/driverCenter/etc/app/api/queryEtcStatus" to "GET",
        "/driverCenter/etc/app/api/sendMsgVersionTwo" to "POST",
        "/driverCenter/etc/app/api/signVersionTwo" to "POST",
        "/driverCenter/etc/app/api/smsCode" to "POST",
        "/driverCenter/etc/app/api/submitOrder" to "POST",
        "/driverCenter/etc/credential/getCredentialInfo" to "POST",
        "/driverCenter/etc/credential/save" to "POST",
        "/driverCenter/etc/uploadImg" to "POST",
        "/appserver/api/fence/cancelFenceNew" to "POST",
        "/appserver/api/fence/getFencelist" to "POST",
        "/appserver/api/fence/setFenceNew" to "POST",
        "/app2/api/file/clear-take-photo" to "GET",
        "/app2/api/file/cloud" to "GET",
        "/app2/api/file/delete" to "GET",
        "/app2/api/file/download" to "GET",
        "/app2/api/file/get-upload-url" to "GET",
        "/app2/api/file/info" to "GET",
        "/app2/api/file/register" to "POST",
        "/appserver/api/file/deleteByUserIdAndCarId" to "POST",
        "/appserver/api/file/getMediaFilesByTaskId" to "POST",
        "/appserver/api/file/getMediaFilesByUserIdAndCarId" to "POST",
        "/appserver/api/file/removeFileByRecordIds" to "POST",
        "/app-apigw/fmto/api/v3.1/maintain/app/carConfig" to "GET",
        "/app-apigw/fmto/api/v3.1/maintain/check" to "GET",
        "/app-apigw/fmto/api/v3.1/maintain/item" to "GET",
        "/app-apigw/fmto/api/v3.1/maintain/manual" to "GET",
        "/app-apigw/fmto/api/v3.1/maintain/records/create" to "GET",
        "/app-apigw/fmto/api/v3.1/maintain/records/update" to "POST",
        "/appserver/api/free/getTopUser" to "POST",
        "/appserver/api/huservice/deleteOrder" to "GET",
        "/appserver/api/huservice/orderDetails" to "GET",
        "/appserver/api/huservice/purchaseGoods" to "POST",
        "/appserver/api/huservice/queryPointBalance" to "POST",
        "/appserver/api/im/userAdd" to "POST",
        "/appserver/api/index/getCarData" to "POST",
        "/appserver/api/information/deleteInfoByTime" to "POST",
        "/appserver/api/information/deleteInfoByTrackIds" to "POST",
        "/appserver/api/information/getAllLatestInfo" to "GET",
        "/appserver/api/information/getUnReadInfoNumber" to "POST",
        "/appserver/api/information/pageReceiverInfo" to "POST",
        "/appserver/api/information/updateInformationStatus" to "POST",
        "/appserver/api/information/updateReadStatusByTime" to "GET",
        "/appserver/api/insurance/getList" to "POST",
        "/appserver/api/intelligence/getAnswerNew" to "POST",
        "/appserver/api/intelligence/getEvaluation" to "POST",
        "/appserver/api/intelligence/getIncallData" to "GET",
        "/appserver/api/intelligence/getNoAnswer" to "POST",
        "/appserver/api/intelligence/xiaoanHomePageCollocation" to "GET",
        "/appserver/api/jd/activeAndBindDevice" to "POST",
        "/appserver/api/maintenance/delete" to "POST",
        "/app2/api/mall/agent-list" to "GET",
        "/app2/api/mall/digital/balance" to "GET",
        "/app2/api/mall/digital/balance/app" to "GET",
        "/app2/api/mall/digital/goods" to "GET",
        "/app2/api/mall/digital/goods/detail" to "GET",
        "/app2/api/mall/digital/orders" to "GET",
        "/app2/api/mall/digital/orders/detail" to "GET",
        "/app2/api/mall/getPayInfo" to "GET",
        "/app2/api/mall/order-cancel" to "GET",
        "/appserver/api/manual/getAllManualNew" to "POST",
        "/appserver/api/manual/getMyManualNew" to "POST",
        "/mt/uc/api/maintenance/delete" to "POST",
        "/mt/uc/api/maintenance/history" to "GET",
        "/mt/uc/api/maintenance/next" to "GET",
        "/mt/uc/api/maintenance/selectInitItem" to "GET",
        "/mt/uc/api/trade/date" to "GET",
        "/mt/uc/api/trade/dealer/adviser" to "GET",
        "/mt/uc/api/trade/dealer/list" to "GET",
        "/mt/uc/api/trade/list" to "GET",
        "/mt/uc/api/trade/lock" to "POST",
        "/mt/uc/api/trade/order" to "POST",
        "/mt/uc/api/trade/order/cancel" to "POST",
        "/mt/uc/api/trade/order/detail" to "GET",
        "/mt/uc/api/trade/order/list" to "GET",
        "/mt/uc/api/trade/time" to "GET",
        "/appserver/api/oauth/wt/getBindStaus" to "POST",
        "/oauth/api/tencent_aic/cancelQrCodeOauth" to "POST",
        "/oauth/api/tencent_aic/confirmLogin" to "POST",
        "/oauth/token" to "POST",
        "/app2/api/oauth2login/token/stageOne" to "POST",
        "/app2/api/ocr/recognizeGeneralInvoice" to "POST",
        "/open/api/v2/car/control/notify_nav" to "POST",
        "/openService/oscarcontrol/car/api/V2/carControl" to "POST",
        "/openService/oscarcontrol/car/api/V2/getTaskIdResult" to "GET",
        "/openService/oscarcontrol/car/api/car-condition-map/query" to "GET",
        "/app2/api/v3/optimized/user/cars-search" to "POST",
        "/app-apigw/orchestrate/api/smart-trip/vehicle/v1.0/list" to "GET",
        "/app2/api/ota/appointment-upgrade" to "GET",
        "/app2/api/ota/get-appointment-upgrade-record" to "GET",
        "/app2/api/ota/get-order-result" to "GET",
        "/app2/api/ota/get-upgrade-detail" to "GET",
        "/appserver/api/ota/clients/cancelOrderUpgrade" to "POST",
        "/appserver/api/ota/clients/editOrderUpgradeTime" to "POST",
        "/appserver/api/ota/clients/getLatestOrderHistoryRecord" to "POST",
        "/appserver/api/ota/clients/getOrderUpgrade" to "POST",
        "/appserver/api/ota/clients/getRemoteUpgradeList" to "POST",
        "/appserver/api/ota/clients/getUpgradeInfo" to "POST",
        "/appserver/api/ota/clients/immediateInstall" to "POST",
        "/appserver/api/ota/clients/orderUpgrade" to "POST",
        "/ota/api/clients/apk/info" to "POST",
        "/ota/api/clients/apk/versionFeature" to "POST",
        "/ota/api/clients/apps/download" to "POST",
        "/ota/api/clients/apps/modules" to "POST",
        "/ota/api/clients/apps/validate" to "POST",
        "/ota/api/clients/modules/download" to "POST",
        "/app2/api/pay/resource-list" to "GET",
        "/app2/api/v2/pin/get-pin-set" to "POST",
        "/app2/api/v2/pin/update-pin-set" to "GET",
        "/app2/api/protocol/query-empower-info" to "POST",
        "/app2/api/qp/star" to "POST",
        "/appserver/api/rank/getRankList" to "POST",
        "/app2/api/v2/real-name-auth/bind" to "POST",
        "/app2/api/v2/real-name-auth/check-car" to "GET",
        "/app2/api/v2/real-name-auth/check-ticket" to "POST",
        "/app2/api/v2/real-name-auth/get-live-result" to "GET",
        "/app2/api/v2/real-name-auth/get-live-type" to "POST",
        "/app2/api/v2/real-name-auth/get-supplement-cert-info" to "GET",
        "/app2/api/v2/real-name-auth/get-supplement-list" to "GET",
        "/app2/api/v2/real-name-auth/get-supplement-status" to "GET",
        "/app2/api/v2/real-name-auth/get-text" to "GET",
        "/app2/api/v2/real-name-auth/supplement-real-name" to "POST",
        "/app2/api/v2/real-name-auth/unbind-second-car" to "POST",
        "/app2/api/v3/real-name-auth/filedown/" to "GET",
        "/app2/api/v3/real-name-auth/getLiveRes" to "GET",
        "/app2/api/v3/real-name-auth/getLivingCheckUrl" to "POST",
        "/app2/api/v3/real-name-auth/getProtocol" to "GET",
        "/app2/api/v3/real-name-auth/getRealNameRecord" to "GET",
        "/app2/api/v3/real-name-auth/vinCheck" to "GET",
        "/app2/api/v3/real-name-auth/vinCheckSecondHand" to "GET",
        "/app2/api/realname/bind" to "POST",
        "/app2/api/rear-bluetooth/bind-bluetooth-key" to "POST",
        "/app2/api/resource/detail" to "GET",
        "/app2/api/resource/list" to "GET",
        "/app2/api/v2/script/add" to "POST",
        "/app2/api/v2/script/addOrUpdate" to "POST",
        "/app2/api/v2/script/addorupdate" to "POST",
        "/app2/api/v2/script/batchDel" to "POST",
        "/app2/api/v2/script/capacity" to "GET",
        "/app2/api/v2/script/cmd/tree" to "GET",
        "/app2/api/v2/script/copyFromSys" to "POST",
        "/app2/api/v2/script/del" to "POST",
        "/app2/api/v2/script/edit" to "POST",
        "/app2/api/v2/script/enable" to "POST",
        "/app2/api/v2/script/event/tree" to "GET",
        "/app2/api/v2/script/get-describe-model" to "POST",
        "/app2/api/v2/script/myList" to "POST",
        "/app2/api/v2/script/mylist" to "POST",
        "/app2/api/v2/script/order" to "POST",
        "/app2/api/v2/script/orderby" to "POST",
        "/app2/api/v2/script/params" to "POST",
        "/app2/api/v2/script/properties/dynamic/tree" to "GET",
        "/app2/api/v2/script/setAuto" to "POST",
        "/app2/api/v2/script/specialList" to "GET",
        "/app2/api/v2/script/sysList" to "GET",
        "/app2/api/v2/script/update-description" to "POST",
        "/app2/api/v2/script/updateCheck" to "POST",
        "/app2/api/v2/script/updateDescription" to "POST",
        "/app2/api/v2/script/updateResp" to "POST",
        "/app2/api/v2/script-card/updateResp" to "POST",
        "/app2/api/security/key" to "GET",
        "/app2/api/v2/security/key" to "GET",
        "/app2/api/v2/security-guard/add-accredit" to "POST",
        "/app2/api/v2/security-guard/get-accredit" to "POST",
        "/app2/api/v2/security-guard/update-accredit" to "POST",
        "/app2/api/v2/security-guard/update-scenario" to "POST",
        "/app/api/1.0/server/host" to "GET",
        "/appserver/api/share/createShare" to "POST",
        "/app-apigw/shop/api/v1/app/pay/cycle-pay/agreement-apply" to "POST",
        "/app-apigw/shop/api/v1/app/pay/cycle-pay/check-agreement-condition" to "GET",
        "/app-apigw/shop/api/v1/app/pay/cycle-pay/query-agreement-detail" to "GET",
        "/app-apigw/shop/api/v1/app/pay/cycle-pay/query-agreement-list" to "GET",
        "/app-apigw/shop/api/v1/app/pay/cycle-pay/un-agreement-apply" to "POST",
        "/app-apigw/shop/api/v1/app/pay/query-pay-method-by-commercial" to "GET",
        "/app-apigw/shop/api/v1/app/redeem-code/consume" to "GET",
        "/app-apigw/shop/api/v1/app/rights/carrier-data/balance-list" to "POST",
        "/app2/api/shop/advertise/query-advertise-list" to "GET",
        "/app2/api/shop/check-rights-by-codes" to "POST",
        "/app2/api/shop/get-pay-message" to "GET",
        "/app2/api/shop/goods-label/get-label-by-condition" to "GET",
        "/app2/api/shop/goods/goods-check-for-app-version" to "GET",
        "/app2/api/shop/list" to "GET",
        "/app2/api/shop/order-cancel" to "POST",
        "/app2/api/shop/order-delete" to "GET",
        "/app2/api/shop/order-detail" to "GET",
        "/app2/api/shop/order-place" to "GET",
        "/app2/api/shop/order-search" to "GET",
        "/app2/api/shop/query-goods-detail" to "GET",
        "/app2/api/shop/query-goods-list" to "GET",
        "/app2/api/shop/redeem-code/detail" to "GET",
        "/app2/api/shop/rights/app-skin-rights-list" to "GET",
        "/app2/api/shop/skin/skin-compound" to "POST",
        "/app2/api/smart-trip/" to "GET",
        "/app2/api/smart-trip/delete/" to "POST",
        "/app2/api/smart-trip/enable-status/" to "POST",
        "/app2/api/smart-trip/execute/" to "POST",
        "/app2/api/smart-trip/execute/status" to "GET",
        "/app2/api/smart-trip/get-history" to "GET",
        "/app2/api/smart-trip/list" to "GET",
        "/appserver/api/sms/getImageCode" to "POST",
        "/appserver/api/sms/sendVerifyCodeWithImage" to "POST",
        "/app2/api/store-lottery/award-list" to "GET",
        "/app2/api/store-lottery/award-record" to "GET",
        "/app2/api/store-lottery/draw" to "GET",
        "/app2/api/store-lottery/event-award-record" to "GET",
        "/app2/api/store-lottery/event-list" to "GET",
        "/app2/api/store-lottery/get-detail" to "GET",
        "/app2/api/store-lottery/surplus-times" to "GET",
        "/app2/api/store-lottery/whether-add-times" to "GET",
        "/appserver/api/third/getBindingStatus" to "POST",
        "/appserver/api/third/thirdAcountUnbind" to "POST",
        "/app2/api/trajectory/delete" to "GET",
        "/app2/api/trajectory/detail" to "GET",
        "/app2/api/trajectory/drive-experience" to "GET",
        "/app2/api/trajectory/enable" to "GET",
        "/app2/api/trajectory/list" to "GET",
        "/app2/api/trajectory/range-by-date" to "GET",
        "/app2/api/trajectory/status" to "POST",
        "/api/user/create" to "POST",
        "/api/user/faceIdDelete" to "POST",
        "/api/user/getFaceIdRegisterList" to "POST",
        "/api/user/getReplyStatus" to "POST",
        "/api/user/getUserTucaoAll" to "POST",
        "/api/user/login" to "POST",
        "/api/user/logout" to "POST",
        "/api/user/mobileLogin" to "POST",
        "/api/user/tucao" to "POST",
        "/api/user/tucaoIsExsit" to "POST",
        "/api/user/tucaoReply" to "POST",
        "/app2/api/user/cars" to "POST",
        "/app2/api/user/info/by-mobile" to "GET",
        "/app2/api/user/login/code" to "POST",
        "/app2/api/v3/user/cars-by-brand-codes" to "GET",
        "/app2/api/v3/user/cars-by-brand-codes-paged" to "GET",
        "/appauth/api/v2/user/sercret-login-solid" to "POST",
        "/appserver/api/user/checkCar" to "GET",
        "/appserver/api/user/checkPhone" to "POST",
        "/appserver/api/user/createStepOne" to "POST",
        "/appserver/api/user/createStepTwo" to "POST",
        "/appserver/api/user/createStepTwoSecret" to "POST",
        "/appserver/api/user/deleteBindCarList" to "POST",
        "/appserver/api/user/findPassword" to "POST",
        "/appserver/api/user/findPasswordStepOne" to "POST",
        "/appserver/api/user/findPasswordStepTwo" to "POST",
        "/appserver/api/user/findPasswordStepTwoSecret" to "POST",
        "/appserver/api/user/getBindCarList" to "POST",
        "/appserver/api/user/getUserInfoByToken" to "POST",
        "/appserver/api/user/unbindCar" to "POST",
        "/appserver/api/user/updatePasswordBytoken" to "POST",
        "/appserver/api/user/updatePhone" to "POST",
        "/app2/api/user-profile/get-profile" to "GET",
        "/app2/api/user-profile/update-profile" to "POST",
        "/appserver/api/violation/getCarWarn" to "POST",
        "/appserver/api/violation/getCarWarnByAuth" to "POST",
        "/appserver/api/violation/getCityList" to "POST",
        "/app-apigw/vot-api-server/api/product/getProtocolTypeByCarId" to "POST",
        "/app-apigw/vot-api-server/api/v1/logHistory/cmdLogPage" to "POST",
        "/app-apigw/vot-connect-conf-center/api/device/appGetCarConfFunc" to "POST",
        "/app-apigw/vot-vrtm-car-condition/api/car/condition/latest/get" to "GET",
        "/wiki/uc/api/admin/collection/list" to "GET",
        "/wiki/uc/api/block" to "GET",
        "/wiki/uc/api/block" to "GET",
        "/wiki/uc/api/thread/view" to "GET",
        "/wiki/uc/api/thread/view" to "GET",
    )

    /** 全部接口（调试页用） */
    val ALL: List<Pair<String, String>> = listOf(
        "/appserver/AI/getAnswer" to "POST",
        "/appserver/AI/getHotQuestion" to "POST",
        "/appserver/AI/getTucaoContentType" to "POST",
        "/app2/api/actives/isInvolevdActivity" to "GET",
        "/app2/api/ad/" to "POST",
        "/appserver/api/appLog/recordAppLogWithToken" to "POST",
        "/appserver/api/appResource/get3dCarResource" to "POST",
        "/appserver/api/appResource/getExchangeCodeAllowance" to "POST",
        "/appService/btKey/bindCar" to "POST",
        "/appService/btKey/getCheckCode" to "POST",
        "/appService/btKey/getSN" to "POST",
        "/appService/btKey/syncUser" to "POST",
        "/appService/face/getAllUser" to "POST",
        "/appserver/api/appShare/create" to "POST",
        "/app2/api/bluetooth/auth_code" to "POST",
        "/app2/api/bluetooth/check_code" to "POST",
        "/cac/api/v1/oauth2/refresh_token" to "POST",
        "/cac/api/v1/oauth2/refresh_token" to "GET",
        "/api/car/control" to "POST",
        "/api/car/controlAuth" to "POST",
        "/api/car/getControlInfo" to "POST",
        "/api/car/getControlInfoByTaskId" to "POST",
        "/api/car/getControlStatus" to "POST",
        "/api/car/getRemainWakeupTimes" to "POST",
        "/api/car/shareDigitaKey" to "POST",
        "/api/car/wakeupTu" to "POST",
        "/api/v2/car/get-detail-by-vin" to "GET",
        "/app2/api/car/authUser" to "POST",
        "/app2/api/car/checkUser" to "POST",
        "/app2/api/car/data" to "GET",
        "/app2/api/car/detail" to "GET",
        "/app2/api/car/func" to "GET",
        "/app2/api/car/location" to "GET",
        "/app2/api/car/manual" to "GET",
        "/app2/api/car/perms" to "GET",
        "/app2/api/car/removeUser" to "GET",
        "/app2/api/car/revoke" to "POST",
        "/app2/api/car/share/checkPhone" to "POST",
        "/app2/api/car/share/func" to "GET",
        "/app2/api/car/sharerInfo" to "GET",
        "/app2/api/car/update" to "GET",
        "/app2/api/car/users" to "GET",
        "/app2/api/v2/car/authCar" to "GET",
        "/app2/api/v2/car/delete-history-by-id" to "GET",
        "/app2/api/v2/car/getSharerInfo" to "GET",
        "/app2/api/v2/car/perms" to "GET",
        "/app2/api/v2/car/share/func" to "GET",
        "/app2/api/v2/car/users" to "GET",
        "/app2/api/v3/car/auth-car" to "POST",
        "/app2/api/v3/car/share/func" to "POST",
        "/app2/api/v3/car/share/limit" to "GET",
        "/appserver/api/car/addDemoCar" to "POST",
        "/appserver/api/car/checkPin" to "POST",
        "/appserver/api/car/findPin" to "POST",
        "/appserver/api/car/getFreeProduct" to "POST",
        "/appserver/api/car/getOilTypeList" to "GET",
        "/appserver/api/car/isCorrectPin" to "POST",
        "/appserver/api/car/sendActiveSMS" to "POST",
        "/appserver/api/car/setPin" to "POST",
        "/app2/api/car-report/car-energy-trend" to "GET",
        "/app2/api/car-report/car-report-day" to "GET",
        "/app2/api/car-report/car-report-month" to "GET",
        "/app2/api/car-report/get-status" to "GET",
        "/app2/api/car-report/getCarUseReportMonth" to "GET",
        "/app2/api/car-report/mileage-rank-like" to "GET",
        "/app2/api/car-report/mileage-rank-list" to "GET",
        "/app2/api/car-report/mileage-rank-my" to "GET",
        "/appserver/api/carDriveInfoCount/geCarDriveInfoByUser" to "POST",
        "/appserver/api/carDriveInfoCount/setDrivingHistroyClose" to "GET",
        "/appserver/api/carDriveInfoCount/setDrivingHistroyCloseWithPin" to "POST",
        "/appserver/api/carSeries/getCarSeriesByParentsId" to "POST",
        "/appserver/api/carSeries/getFileSource" to "POST",
        "/appserver/api/carSeries/getRootCarSeries" to "POST",
        "/appserver/api/carcheck/getAllCheckItem" to "POST",
        "/appserver/api/carcheck/getCheckResult" to "POST",
        "/appserver/api/cardata/getCarLocation" to "POST",
        "/appserver/api/cardata/getRankPercentByMileage" to "POST",
        "/appserver/api/cardata/historyTrackDetail" to "POST",
        "/appserver/api/config/getBaseConfig" to "POST",
        "/app-apigw/content-api/api/v1/protocol/query-protocol-empower-info" to "GET",
        "/app2/api/control/auth" to "POST",
        "/app2/api/control/change-pin" to "POST",
        "/app2/api/control/check-pin" to "POST",
        "/app2/api/control/createPinVerifyCode" to "POST",
        "/app2/api/control/execute" to "POST",
        "/app2/api/control/reset-pin" to "POST",
        "/app2/api/control/set-pin" to "POST",
        "/app2/api/v2/control/preset" to "POST",
        "/app2/api/v2/control/wifi-setting" to "GET",
        "/app2/api/v3/control/change-pin" to "POST",
        "/app2/api/v5/control/get-pin-expiration" to "POST",
        "/app2/api/v5/control/set-pin-expiration" to "GET",
        "/appserver/api/dealer/getCities" to "GET",
        "/appserver/api/destination/create" to "POST",
        "/appserver/api/destination/weChatShared" to "POST",
        "/api/device/getOtaUpgradeProcess" to "POST",
        "/api/device/getTboxUpdatePackage" to "POST",
        "/api/device/getUpdatePackage" to "POST",
        "/api/device/tboxUpdatePackageDownload" to "POST",
        "/api/device/tboxUpdatePackageInstall" to "POST",
        "/api/device/updatePackageInstall" to "POST",
        "/app2/api/device/check" to "GET",
        "/app2/api/device/upload" to "POST",
        "/appserver/api/device/getDeviceInfoByVin" to "POST",
        "/appserver/api/device/getDeviceListByCarId" to "POST",
        "/appserver/api/device/getDeviceListByCarIdWithHu" to "POST",
        "/appserver/api/device/getEnCodeTerminalWifiSetting" to "GET",
        "/appserver/api/device/getTerminalWifiSetting" to "POST",
        "/appserver/api/device/unbind" to "POST",
        "/dg/app/api/check/details" to "POST",
        "/dg/app/api/check/list" to "POST",
        "/dg/app/api/check/pressure-health" to "GET",
        "/dg/app/api/check/result" to "POST",
        "/driverCenter/etc/app/api/getCmdResult" to "POST",
        "/driverCenter/etc/app/api/queryEtcShowFlag" to "POST",
        "/driverCenter/etc/app/api/queryEtcStatus" to "GET",
        "/driverCenter/etc/app/api/sendMsgVersionTwo" to "POST",
        "/driverCenter/etc/app/api/signVersionTwo" to "POST",
        "/driverCenter/etc/app/api/smsCode" to "POST",
        "/driverCenter/etc/app/api/submitOrder" to "POST",
        "/driverCenter/etc/credential/getCredentialInfo" to "POST",
        "/driverCenter/etc/credential/save" to "POST",
        "/driverCenter/etc/uploadImg" to "POST",
        "/appserver/api/fence/cancelFenceNew" to "POST",
        "/appserver/api/fence/getFencelist" to "POST",
        "/appserver/api/fence/setFenceNew" to "POST",
        "/app2/api/file/clear-take-photo" to "GET",
        "/app2/api/file/cloud" to "GET",
        "/app2/api/file/delete" to "GET",
        "/app2/api/file/download" to "GET",
        "/app2/api/file/get-upload-url" to "GET",
        "/app2/api/file/info" to "GET",
        "/app2/api/file/register" to "POST",
        "/appserver/api/file/deleteByUserIdAndCarId" to "POST",
        "/appserver/api/file/getMediaFilesByTaskId" to "POST",
        "/appserver/api/file/getMediaFilesByUserIdAndCarId" to "POST",
        "/appserver/api/file/removeFileByRecordIds" to "POST",
        "/app-apigw/fmto/api/v3.1/maintain/app/carConfig" to "GET",
        "/app-apigw/fmto/api/v3.1/maintain/check" to "GET",
        "/app-apigw/fmto/api/v3.1/maintain/item" to "GET",
        "/app-apigw/fmto/api/v3.1/maintain/manual" to "GET",
        "/app-apigw/fmto/api/v3.1/maintain/records/create" to "GET",
        "/app-apigw/fmto/api/v3.1/maintain/records/update" to "POST",
        "/appserver/api/free/getTopUser" to "POST",
        "/appserver/api/huservice/deleteOrder" to "GET",
        "/appserver/api/huservice/orderDetails" to "GET",
        "/appserver/api/huservice/purchaseGoods" to "POST",
        "/appserver/api/huservice/queryPointBalance" to "POST",
        "/appserver/api/im/userAdd" to "POST",
        "/appserver/api/index/getCarData" to "POST",
        "/appserver/api/information/deleteInfoByTime" to "POST",
        "/appserver/api/information/deleteInfoByTrackIds" to "POST",
        "/appserver/api/information/getAllLatestInfo" to "GET",
        "/appserver/api/information/getUnReadInfoNumber" to "POST",
        "/appserver/api/information/pageReceiverInfo" to "POST",
        "/appserver/api/information/updateInformationStatus" to "POST",
        "/appserver/api/information/updateReadStatusByTime" to "GET",
        "/appserver/api/insurance/getList" to "POST",
        "/appserver/api/intelligence/getAnswerNew" to "POST",
        "/appserver/api/intelligence/getEvaluation" to "POST",
        "/appserver/api/intelligence/getIncallData" to "GET",
        "/appserver/api/intelligence/getNoAnswer" to "POST",
        "/appserver/api/intelligence/xiaoanHomePageCollocation" to "GET",
        "/appserver/api/jd/activeAndBindDevice" to "POST",
        "/appserver/api/maintenance/delete" to "POST",
        "/app2/api/mall/agent-list" to "GET",
        "/app2/api/mall/digital/balance" to "GET",
        "/app2/api/mall/digital/balance/app" to "GET",
        "/app2/api/mall/digital/goods" to "GET",
        "/app2/api/mall/digital/goods/detail" to "GET",
        "/app2/api/mall/digital/orders" to "GET",
        "/app2/api/mall/digital/orders/detail" to "GET",
        "/app2/api/mall/getPayInfo" to "GET",
        "/app2/api/mall/order-cancel" to "GET",
        "/appserver/api/manual/getAllManualNew" to "POST",
        "/appserver/api/manual/getMyManualNew" to "POST",
        "/mt/uc/api/maintenance/delete" to "POST",
        "/mt/uc/api/maintenance/history" to "GET",
        "/mt/uc/api/maintenance/next" to "GET",
        "/mt/uc/api/maintenance/selectInitItem" to "GET",
        "/mt/uc/api/trade/date" to "GET",
        "/mt/uc/api/trade/dealer/adviser" to "GET",
        "/mt/uc/api/trade/dealer/list" to "GET",
        "/mt/uc/api/trade/list" to "GET",
        "/mt/uc/api/trade/lock" to "POST",
        "/mt/uc/api/trade/order" to "POST",
        "/mt/uc/api/trade/order/cancel" to "POST",
        "/mt/uc/api/trade/order/detail" to "GET",
        "/mt/uc/api/trade/order/list" to "GET",
        "/mt/uc/api/trade/time" to "GET",
        "/appserver/api/oauth/wt/getBindStaus" to "POST",
        "/oauth/api/tencent_aic/cancelQrCodeOauth" to "POST",
        "/oauth/api/tencent_aic/confirmLogin" to "POST",
        "/oauth/token" to "POST",
        "/app2/api/oauth2login/token/stageOne" to "POST",
        "/app2/api/ocr/recognizeGeneralInvoice" to "POST",
        "/open/api/v2/car/control/notify_nav" to "POST",
        "/openService/oscarcontrol/car/api/V2/carControl" to "POST",
        "/openService/oscarcontrol/car/api/V2/getTaskIdResult" to "GET",
        "/openService/oscarcontrol/car/api/car-condition-map/query" to "GET",
        "/app2/api/v3/optimized/user/cars-search" to "POST",
        "/app-apigw/orchestrate/api/smart-trip/vehicle/v1.0/list" to "GET",
        "/app2/api/ota/appointment-upgrade" to "GET",
        "/app2/api/ota/get-appointment-upgrade-record" to "GET",
        "/app2/api/ota/get-order-result" to "GET",
        "/app2/api/ota/get-upgrade-detail" to "GET",
        "/appserver/api/ota/clients/cancelOrderUpgrade" to "POST",
        "/appserver/api/ota/clients/editOrderUpgradeTime" to "POST",
        "/appserver/api/ota/clients/getLatestOrderHistoryRecord" to "POST",
        "/appserver/api/ota/clients/getOrderUpgrade" to "POST",
        "/appserver/api/ota/clients/getRemoteUpgradeList" to "POST",
        "/appserver/api/ota/clients/getUpgradeInfo" to "POST",
        "/appserver/api/ota/clients/immediateInstall" to "POST",
        "/appserver/api/ota/clients/orderUpgrade" to "POST",
        "/ota/api/clients/apk/info" to "POST",
        "/ota/api/clients/apk/versionFeature" to "POST",
        "/ota/api/clients/apps/download" to "POST",
        "/ota/api/clients/apps/modules" to "POST",
        "/ota/api/clients/apps/validate" to "POST",
        "/ota/api/clients/modules/download" to "POST",
        "/app2/api/pay/resource-list" to "GET",
        "/app2/api/v2/pin/get-pin-set" to "POST",
        "/app2/api/v2/pin/update-pin-set" to "GET",
        "/app2/api/protocol/query-empower-info" to "POST",
        "/app2/api/qp/star" to "POST",
        "/appserver/api/rank/getRankList" to "POST",
        "/app2/api/v2/real-name-auth/bind" to "POST",
        "/app2/api/v2/real-name-auth/check-car" to "GET",
        "/app2/api/v2/real-name-auth/check-ticket" to "POST",
        "/app2/api/v2/real-name-auth/get-live-result" to "GET",
        "/app2/api/v2/real-name-auth/get-live-type" to "POST",
        "/app2/api/v2/real-name-auth/get-supplement-cert-info" to "GET",
        "/app2/api/v2/real-name-auth/get-supplement-list" to "GET",
        "/app2/api/v2/real-name-auth/get-supplement-status" to "GET",
        "/app2/api/v2/real-name-auth/get-text" to "GET",
        "/app2/api/v2/real-name-auth/supplement-real-name" to "POST",
        "/app2/api/v2/real-name-auth/unbind-second-car" to "POST",
        "/app2/api/v3/real-name-auth/filedown/" to "GET",
        "/app2/api/v3/real-name-auth/getLiveRes" to "GET",
        "/app2/api/v3/real-name-auth/getLivingCheckUrl" to "POST",
        "/app2/api/v3/real-name-auth/getProtocol" to "GET",
        "/app2/api/v3/real-name-auth/getRealNameRecord" to "GET",
        "/app2/api/v3/real-name-auth/vinCheck" to "GET",
        "/app2/api/v3/real-name-auth/vinCheckSecondHand" to "GET",
        "/app2/api/realname/bind" to "POST",
        "/app2/api/rear-bluetooth/bind-bluetooth-key" to "POST",
        "/app2/api/resource/detail" to "GET",
        "/app2/api/resource/list" to "GET",
        "/app2/api/v2/script/add" to "POST",
        "/app2/api/v2/script/addOrUpdate" to "POST",
        "/app2/api/v2/script/addorupdate" to "POST",
        "/app2/api/v2/script/batchDel" to "POST",
        "/app2/api/v2/script/capacity" to "GET",
        "/app2/api/v2/script/cmd/tree" to "GET",
        "/app2/api/v2/script/copyFromSys" to "POST",
        "/app2/api/v2/script/del" to "POST",
        "/app2/api/v2/script/edit" to "POST",
        "/app2/api/v2/script/enable" to "POST",
        "/app2/api/v2/script/event/tree" to "GET",
        "/app2/api/v2/script/get-describe-model" to "POST",
        "/app2/api/v2/script/myList" to "POST",
        "/app2/api/v2/script/mylist" to "POST",
        "/app2/api/v2/script/order" to "POST",
        "/app2/api/v2/script/orderby" to "POST",
        "/app2/api/v2/script/params" to "POST",
        "/app2/api/v2/script/properties/dynamic/tree" to "GET",
        "/app2/api/v2/script/setAuto" to "POST",
        "/app2/api/v2/script/specialList" to "GET",
        "/app2/api/v2/script/sysList" to "GET",
        "/app2/api/v2/script/update-description" to "POST",
        "/app2/api/v2/script/updateCheck" to "POST",
        "/app2/api/v2/script/updateDescription" to "POST",
        "/app2/api/v2/script/updateResp" to "POST",
        "/app2/api/v2/script-card/updateResp" to "POST",
        "/app2/api/security/key" to "GET",
        "/app2/api/v2/security/key" to "GET",
        "/app2/api/v2/security-guard/add-accredit" to "POST",
        "/app2/api/v2/security-guard/get-accredit" to "POST",
        "/app2/api/v2/security-guard/update-accredit" to "POST",
        "/app2/api/v2/security-guard/update-scenario" to "POST",
        "/app/api/1.0/server/host" to "GET",
        "/appserver/api/share/createShare" to "POST",
        "/app-apigw/shop/api/v1/app/pay/cycle-pay/agreement-apply" to "POST",
        "/app-apigw/shop/api/v1/app/pay/cycle-pay/check-agreement-condition" to "GET",
        "/app-apigw/shop/api/v1/app/pay/cycle-pay/query-agreement-detail" to "GET",
        "/app-apigw/shop/api/v1/app/pay/cycle-pay/query-agreement-list" to "GET",
        "/app-apigw/shop/api/v1/app/pay/cycle-pay/un-agreement-apply" to "POST",
        "/app-apigw/shop/api/v1/app/pay/query-pay-method-by-commercial" to "GET",
        "/app-apigw/shop/api/v1/app/redeem-code/consume" to "GET",
        "/app-apigw/shop/api/v1/app/rights/carrier-data/balance-list" to "POST",
        "/app2/api/shop/advertise/query-advertise-list" to "GET",
        "/app2/api/shop/check-rights-by-codes" to "POST",
        "/app2/api/shop/get-pay-message" to "GET",
        "/app2/api/shop/goods-label/get-label-by-condition" to "GET",
        "/app2/api/shop/goods/goods-check-for-app-version" to "GET",
        "/app2/api/shop/list" to "GET",
        "/app2/api/shop/order-cancel" to "POST",
        "/app2/api/shop/order-delete" to "GET",
        "/app2/api/shop/order-detail" to "GET",
        "/app2/api/shop/order-place" to "GET",
        "/app2/api/shop/order-search" to "GET",
        "/app2/api/shop/query-goods-detail" to "GET",
        "/app2/api/shop/query-goods-list" to "GET",
        "/app2/api/shop/redeem-code/detail" to "GET",
        "/app2/api/shop/rights/app-skin-rights-list" to "GET",
        "/app2/api/shop/skin/skin-compound" to "POST",
        "/app2/api/smart-trip/" to "GET",
        "/app2/api/smart-trip/delete/" to "POST",
        "/app2/api/smart-trip/enable-status/" to "POST",
        "/app2/api/smart-trip/execute/" to "POST",
        "/app2/api/smart-trip/execute/status" to "GET",
        "/app2/api/smart-trip/get-history" to "GET",
        "/app2/api/smart-trip/list" to "GET",
        "/appserver/api/sms/getImageCode" to "POST",
        "/appserver/api/sms/sendVerifyCodeWithImage" to "POST",
        "/app2/api/store-lottery/award-list" to "GET",
        "/app2/api/store-lottery/award-record" to "GET",
        "/app2/api/store-lottery/draw" to "GET",
        "/app2/api/store-lottery/event-award-record" to "GET",
        "/app2/api/store-lottery/event-list" to "GET",
        "/app2/api/store-lottery/get-detail" to "GET",
        "/app2/api/store-lottery/surplus-times" to "GET",
        "/app2/api/store-lottery/whether-add-times" to "GET",
        "/appserver/api/third/getBindingStatus" to "POST",
        "/appserver/api/third/thirdAcountUnbind" to "POST",
        "/app2/api/trajectory/delete" to "GET",
        "/app2/api/trajectory/detail" to "GET",
        "/app2/api/trajectory/drive-experience" to "GET",
        "/app2/api/trajectory/enable" to "GET",
        "/app2/api/trajectory/list" to "GET",
        "/app2/api/trajectory/range-by-date" to "GET",
        "/app2/api/trajectory/status" to "POST",
        "/api/user/create" to "POST",
        "/api/user/faceIdDelete" to "POST",
        "/api/user/getFaceIdRegisterList" to "POST",
        "/api/user/getReplyStatus" to "POST",
        "/api/user/getUserTucaoAll" to "POST",
        "/api/user/login" to "POST",
        "/api/user/logout" to "POST",
        "/api/user/mobileLogin" to "POST",
        "/api/user/tucao" to "POST",
        "/api/user/tucaoIsExsit" to "POST",
        "/api/user/tucaoReply" to "POST",
        "/app2/api/user/cars" to "POST",
        "/app2/api/user/info/by-mobile" to "GET",
        "/app2/api/user/login/code" to "POST",
        "/app2/api/v3/user/cars-by-brand-codes" to "GET",
        "/app2/api/v3/user/cars-by-brand-codes-paged" to "GET",
        "/appauth/api/v2/user/sercret-login-solid" to "POST",
        "/appserver/api/user/checkCar" to "GET",
        "/appserver/api/user/checkPhone" to "POST",
        "/appserver/api/user/createStepOne" to "POST",
        "/appserver/api/user/createStepTwo" to "POST",
        "/appserver/api/user/createStepTwoSecret" to "POST",
        "/appserver/api/user/deleteBindCarList" to "POST",
        "/appserver/api/user/findPassword" to "POST",
        "/appserver/api/user/findPasswordStepOne" to "POST",
        "/appserver/api/user/findPasswordStepTwo" to "POST",
        "/appserver/api/user/findPasswordStepTwoSecret" to "POST",
        "/appserver/api/user/getBindCarList" to "POST",
        "/appserver/api/user/getUserInfoByToken" to "POST",
        "/appserver/api/user/unbindCar" to "POST",
        "/appserver/api/user/updatePasswordBytoken" to "POST",
        "/appserver/api/user/updatePhone" to "POST",
        "/app2/api/user-profile/get-profile" to "GET",
        "/app2/api/user-profile/update-profile" to "POST",
        "/appserver/api/violation/getCarWarn" to "POST",
        "/appserver/api/violation/getCarWarnByAuth" to "POST",
        "/appserver/api/violation/getCityList" to "POST",
        "/app-apigw/vot-api-server/api/product/getProtocolTypeByCarId" to "POST",
        "/app-apigw/vot-api-server/api/v1/logHistory/cmdLogPage" to "POST",
        "/app-apigw/vot-connect-conf-center/api/device/appGetCarConfFunc" to "POST",
        "/app-apigw/vot-vrtm-car-condition/api/car/condition/latest/get" to "GET",
        "/wiki/uc/api/admin/collection/list" to "GET",
        "/wiki/uc/api/block" to "GET",
        "/wiki/uc/api/block" to "GET",
        "/wiki/uc/api/thread/view" to "GET",
        "/wiki/uc/api/thread/view" to "GET",
    )

    /** AI 助手（3 条） */
    object AI {
        /** POST /appserver/AI/getAnswer · micro.cn.com.uni.authentication */
        const val GETANSWER = "/appserver/AI/getAnswer"
        /** POST /appserver/AI/getHotQuestion · micro.cn.com.uni.authentication */
        const val GETHOTQUESTION = "/appserver/AI/getHotQuestion"
        /** POST /appserver/AI/getTucaoContentType · micro.cn.com.uni.authentication */
        const val GETTUCAOCONTENTTYPE = "/appserver/AI/getTucaoContentType"
    }

    /** actives（1 条） */
    object Actives {
        /** GET /app2/api/actives/isInvolevdActivity · micro.cn.com.uni.authentication */
        const val ISINVOLEVDACTIVITY = "/app2/api/actives/isInvolevdActivity"
    }

    /** ad（1 条） */
    object Ad {
        /** POST /app2/api/ad/ · micro.cn.com.uni.authentication */
        const val AD = "/app2/api/ad/"
    }

    /** appLog（1 条） */
    object AppLog {
        /** POST /appserver/api/appLog/recordAppLogWithToken · micro.cn.com.uni.authentication */
        const val RECORDAPPLOGWITHTOKEN = "/appserver/api/appLog/recordAppLogWithToken"
    }

    /** appResource（2 条） */
    object AppResource {
        /** POST /appserver/api/appResource/get3dCarResource · micro.cn.com.uni.authentication */
        const val GET3DCARRESOURCE = "/appserver/api/appResource/get3dCarResource"
        /** POST /appserver/api/appResource/getExchangeCodeAllowance · micro.cn.com.uni.authentication */
        const val GETEXCHANGECODEALLOWANCE = "/appserver/api/appResource/getExchangeCodeAllowance"
    }

    /** appService（5 条） */
    object AppService {
        /** POST /appService/btKey/bindCar · DevApp */
        const val BINDCAR = "/appService/btKey/bindCar"
        /** POST /appService/btKey/getCheckCode · DevApp */
        const val GETCHECKCODE = "/appService/btKey/getCheckCode"
        /** POST /appService/btKey/getSN · DevApp */
        const val GETSN = "/appService/btKey/getSN"
        /** POST /appService/btKey/syncUser · DevApp */
        const val SYNCUSER = "/appService/btKey/syncUser"
        /** POST /appService/face/getAllUser · DevApp */
        const val GETALLUSER = "/appService/face/getAllUser"
    }

    /** appShare（1 条） */
    object AppShare {
        /** POST /appserver/api/appShare/create · micro.cn.com.uni.authentication */
        const val CREATE = "/appserver/api/appShare/create"
    }

    /** 蓝牙钥匙（2 条） */
    object Bluetooth {
        /** POST /app2/api/bluetooth/auth_code · micro.cn.com.uni.authentication */
        const val AUTH_CODE = "/app2/api/bluetooth/auth_code"
        /** POST /app2/api/bluetooth/check_code · micro.cn.com.uni.authentication */
        const val CHECK_CODE = "/app2/api/bluetooth/check_code"
    }

    /** cac（2 条） */
    object Cac {
        /** POST /cac/api/v1/oauth2/refresh_token · DevApp */
        const val REFRESH_TOKEN = "/cac/api/v1/oauth2/refresh_token"
        /** GET /cac/api/v1/oauth2/refresh_token?client_id=bce34639784c4b159e7ebeda9a5d13bb&refresh_token=（原始串含 query） */
        const val REFRESH_TOKEN_2 = "/cac/api/v1/oauth2/refresh_token"
    }

    /** 车辆（41 条） */
    object Car {
        /** POST /api/car/control · micro.cn.com.uni.authentication */
        const val CONTROL = "/api/car/control"
        /** POST /api/car/controlAuth · micro.cn.com.uni.authentication */
        const val CONTROLAUTH = "/api/car/controlAuth"
        /** POST /api/car/getControlInfo · micro.cn.com.uni.authentication */
        const val GETCONTROLINFO = "/api/car/getControlInfo"
        /** POST /api/car/getControlInfoByTaskId · micro.cn.com.uni.authentication */
        const val GETCONTROLINFOBYTASKID = "/api/car/getControlInfoByTaskId"
        /** POST /api/car/getControlStatus · micro.cn.com.uni.authentication */
        const val GETCONTROLSTATUS = "/api/car/getControlStatus"
        /** POST /api/car/getRemainWakeupTimes · micro.cn.com.uni.authentication */
        const val GETREMAINWAKEUPTIMES = "/api/car/getRemainWakeupTimes"
        /** POST /api/car/shareDigitaKey · micro.cn.com.uni.authentication */
        const val SHAREDIGITAKEY = "/api/car/shareDigitaKey"
        /** POST /api/car/wakeupTu · micro.cn.com.uni.authentication */
        const val WAKEUPTU = "/api/car/wakeupTu"
        /** GET /api/v2/car/get-detail-by-vin · micro.cn.com.uni.authentication */
        const val GET_DETAIL_BY_VIN = "/api/v2/car/get-detail-by-vin"
        /** POST /app2/api/car/authUser · micro.cn.com.uni.authentication */
        const val AUTHUSER = "/app2/api/car/authUser"
        /** POST /app2/api/car/checkUser · micro.cn.com.uni.authentication */
        const val CHECKUSER = "/app2/api/car/checkUser"
        /** GET /app2/api/car/data · micro.cn.com.uni.authentication */
        const val DATA = "/app2/api/car/data"
        /** GET /app2/api/car/detail · micro.cn.com.uni.authentication */
        const val DETAIL = "/app2/api/car/detail"
        /** GET /app2/api/car/func · micro.cn.com.uni.authentication */
        const val FUNC = "/app2/api/car/func"
        /** GET /app2/api/car/location · micro.cn.com.uni.authentication */
        const val LOCATION = "/app2/api/car/location"
        /** GET /app2/api/car/manual · micro.cn.com.uni.authentication */
        const val MANUAL = "/app2/api/car/manual"
        /** GET /app2/api/car/perms · micro.cn.com.uni.authentication */
        const val PERMS = "/app2/api/car/perms"
        /** GET /app2/api/car/removeUser · micro.cn.com.uni.authentication */
        const val REMOVEUSER = "/app2/api/car/removeUser"
        /** POST /app2/api/car/revoke · micro.cn.com.uni.authentication */
        const val REVOKE = "/app2/api/car/revoke"
        /** POST /app2/api/car/share/checkPhone · micro.cn.com.uni.authentication */
        const val CHECKPHONE = "/app2/api/car/share/checkPhone"
        /** GET /app2/api/car/share/func · micro.cn.com.uni.authentication */
        const val FUNC_2 = "/app2/api/car/share/func"
        /** GET /app2/api/car/sharerInfo · micro.cn.com.uni.authentication */
        const val SHARERINFO = "/app2/api/car/sharerInfo"
        /** GET /app2/api/car/update · micro.cn.com.uni.authentication */
        const val UPDATE = "/app2/api/car/update"
        /** GET /app2/api/car/users · micro.cn.com.uni.authentication */
        const val USERS = "/app2/api/car/users"
        /** GET /app2/api/v2/car/authCar · micro.cn.com.uni.authentication */
        const val AUTHCAR = "/app2/api/v2/car/authCar"
        /** GET /app2/api/v2/car/delete-history-by-id · micro.cn.com.uni.carList */
        const val DELETE_HISTORY_BY_ID = "/app2/api/v2/car/delete-history-by-id"
        /** GET /app2/api/v2/car/getSharerInfo · micro.cn.com.uni.authentication */
        const val GETSHARERINFO = "/app2/api/v2/car/getSharerInfo"
        /** GET /app2/api/v2/car/perms · micro.cn.com.uni.authentication */
        const val PERMS_2 = "/app2/api/v2/car/perms"
        /** GET /app2/api/v2/car/share/func · micro.cn.com.uni.authentication */
        const val FUNC_3 = "/app2/api/v2/car/share/func"
        /** GET /app2/api/v2/car/users · micro.cn.com.uni.authentication */
        const val USERS_2 = "/app2/api/v2/car/users"
        /** POST /app2/api/v3/car/auth-car · micro.cn.com.uni.carList */
        const val AUTH_CAR = "/app2/api/v3/car/auth-car"
        /** POST /app2/api/v3/car/share/func · micro.cn.com.uni.carList */
        const val FUNC_4 = "/app2/api/v3/car/share/func"
        /** GET /app2/api/v3/car/share/limit · micro.cn.com.uni.carList */
        const val LIMIT = "/app2/api/v3/car/share/limit"
        /** POST /appserver/api/car/addDemoCar · micro.cn.com.uni.authentication */
        const val ADDDEMOCAR = "/appserver/api/car/addDemoCar"
        /** POST /appserver/api/car/checkPin · micro.cn.com.uni.authentication */
        const val CHECKPIN = "/appserver/api/car/checkPin"
        /** POST /appserver/api/car/findPin · micro.cn.com.uni.authentication */
        const val FINDPIN = "/appserver/api/car/findPin"
        /** POST /appserver/api/car/getFreeProduct · micro.cn.com.uni.authentication */
        const val GETFREEPRODUCT = "/appserver/api/car/getFreeProduct"
        /** GET /appserver/api/car/getOilTypeList · micro.cn.com.uni.authentication */
        const val GETOILTYPELIST = "/appserver/api/car/getOilTypeList"
        /** POST /appserver/api/car/isCorrectPin · micro.cn.com.uni.authentication */
        const val ISCORRECTPIN = "/appserver/api/car/isCorrectPin"
        /** POST /appserver/api/car/sendActiveSMS · micro.cn.com.uni.authentication */
        const val SENDACTIVESMS = "/appserver/api/car/sendActiveSMS"
        /** POST /appserver/api/car/setPin · micro.cn.com.uni.authentication */
        const val SETPIN = "/appserver/api/car/setPin"
    }

    /** 车况报告（8 条） */
    object CarReport {
        /** GET /app2/api/car-report/car-energy-trend · micro.cn.com.uni.carReport */
        const val CAR_ENERGY_TREND = "/app2/api/car-report/car-energy-trend"
        /** GET /app2/api/car-report/car-report-day · micro.cn.com.uni.carReport */
        const val CAR_REPORT_DAY = "/app2/api/car-report/car-report-day"
        /** GET /app2/api/car-report/car-report-month · micro.cn.com.uni.carReport */
        const val CAR_REPORT_MONTH = "/app2/api/car-report/car-report-month"
        /** GET /app2/api/car-report/get-status · micro.cn.com.uni.carReport */
        const val GET_STATUS = "/app2/api/car-report/get-status"
        /** GET /app2/api/car-report/getCarUseReportMonth · micro.cn.com.uni.carReportV2 */
        const val GETCARUSEREPORTMONTH = "/app2/api/car-report/getCarUseReportMonth"
        /** GET /app2/api/car-report/mileage-rank-like · micro.cn.com.uni.carReportV2 */
        const val MILEAGE_RANK_LIKE = "/app2/api/car-report/mileage-rank-like"
        /** GET /app2/api/car-report/mileage-rank-list · micro.cn.com.uni.carReportV2 */
        const val MILEAGE_RANK_LIST = "/app2/api/car-report/mileage-rank-list"
        /** GET /app2/api/car-report/mileage-rank-my · micro.cn.com.uni.carReportV2 */
        const val MILEAGE_RANK_MY = "/app2/api/car-report/mileage-rank-my"
    }

    /** carDriveInfoCount（3 条） */
    object CarDriveInfoCount {
        /** POST /appserver/api/carDriveInfoCount/geCarDriveInfoByUser · micro.cn.com.uni.authentication */
        const val GECARDRIVEINFOBYUSER = "/appserver/api/carDriveInfoCount/geCarDriveInfoByUser"
        /** GET /appserver/api/carDriveInfoCount/setDrivingHistroyClose · micro.cn.com.uni.carList */
        const val SETDRIVINGHISTROYCLOSE = "/appserver/api/carDriveInfoCount/setDrivingHistroyClose"
        /** POST /appserver/api/carDriveInfoCount/setDrivingHistroyCloseWithPin · micro.cn.com.uni.authentication */
        const val SETDRIVINGHISTROYCLOSEWITHPIN = "/appserver/api/carDriveInfoCount/setDrivingHistroyCloseWithPin"
    }

    /** carSeries（3 条） */
    object CarSeries {
        /** POST /appserver/api/carSeries/getCarSeriesByParentsId · micro.cn.com.uni.authentication */
        const val GETCARSERIESBYPARENTSID = "/appserver/api/carSeries/getCarSeriesByParentsId"
        /** POST /appserver/api/carSeries/getFileSource · micro.cn.com.uni.authentication */
        const val GETFILESOURCE = "/appserver/api/carSeries/getFileSource"
        /** POST /appserver/api/carSeries/getRootCarSeries · micro.cn.com.uni.authentication */
        const val GETROOTCARSERIES = "/appserver/api/carSeries/getRootCarSeries"
    }

    /** 车检（2 条） */
    object Carcheck {
        /** POST /appserver/api/carcheck/getAllCheckItem · micro.cn.com.uni.authentication */
        const val GETALLCHECKITEM = "/appserver/api/carcheck/getAllCheckItem"
        /** POST /appserver/api/carcheck/getCheckResult · micro.cn.com.uni.authentication */
        const val GETCHECKRESULT = "/appserver/api/carcheck/getCheckResult"
    }

    /** 车辆数据（3 条） */
    object Cardata {
        /** POST /appserver/api/cardata/getCarLocation · micro.cn.com.uni.authentication */
        const val GETCARLOCATION = "/appserver/api/cardata/getCarLocation"
        /** POST /appserver/api/cardata/getRankPercentByMileage · micro.cn.com.uni.authentication */
        const val GETRANKPERCENTBYMILEAGE = "/appserver/api/cardata/getRankPercentByMileage"
        /** POST /appserver/api/cardata/historyTrackDetail · micro.cn.com.uni.authentication */
        const val HISTORYTRACKDETAIL = "/appserver/api/cardata/historyTrackDetail"
    }

    /** 配置（1 条） */
    object Config {
        /** POST /appserver/api/config/getBaseConfig · micro.cn.com.uni.authentication */
        const val GETBASECONFIG = "/appserver/api/config/getBaseConfig"
    }

    /** content-api（1 条） */
    object ContentApi {
        /** GET /app-apigw/content-api/api/v1/protocol/query-protocol-empower-info · micro.cn.com.uni.drivingTrack */
        const val QUERY_PROTOCOL_EMPOWER_INFO = "/app-apigw/content-api/api/v1/protocol/query-protocol-empower-info"
    }

    /** 车控（12 条） */
    object Control {
        /** POST /app2/api/control/auth · micro.cn.com.uni.authentication */
        const val AUTH = "/app2/api/control/auth"
        /** POST /app2/api/control/change-pin · micro.cn.com.uni.authentication */
        const val CHANGE_PIN = "/app2/api/control/change-pin"
        /** POST /app2/api/control/check-pin · micro.cn.com.uni.authentication */
        const val CHECK_PIN = "/app2/api/control/check-pin"
        /** POST /app2/api/control/createPinVerifyCode · micro.cn.com.uni.authentication */
        const val CREATEPINVERIFYCODE = "/app2/api/control/createPinVerifyCode"
        /** POST /app2/api/control/execute · micro.cn.com.uni.authentication */
        const val EXECUTE = "/app2/api/control/execute"
        /** POST /app2/api/control/reset-pin · micro.cn.com.uni.authentication */
        const val RESET_PIN = "/app2/api/control/reset-pin"
        /** POST /app2/api/control/set-pin · micro.cn.com.uni.authentication */
        const val SET_PIN = "/app2/api/control/set-pin"
        /** POST /app2/api/v2/control/preset · micro.cn.com.uni.authentication */
        const val PRESET = "/app2/api/v2/control/preset"
        /** GET /app2/api/v2/control/wifi-setting · micro.cn.com.uni.authentication */
        const val WIFI_SETTING = "/app2/api/v2/control/wifi-setting"
        /** POST /app2/api/v3/control/change-pin · micro.cn.com.uni.carList */
        const val CHANGE_PIN_2 = "/app2/api/v3/control/change-pin"
        /** POST /app2/api/v5/control/get-pin-expiration · micro.cn.com.uni.carList */
        const val GET_PIN_EXPIRATION = "/app2/api/v5/control/get-pin-expiration"
        /** GET /app2/api/v5/control/set-pin-expiration · micro.cn.com.uni.carList */
        const val SET_PIN_EXPIRATION = "/app2/api/v5/control/set-pin-expiration"
    }

    /** dealer（1 条） */
    object Dealer {
        /** GET /appserver/api/dealer/getCities · micro.cn.com.uni.authentication */
        const val GETCITIES = "/appserver/api/dealer/getCities"
    }

    /** destination（2 条） */
    object Destination {
        /** POST /appserver/api/destination/create · micro.cn.com.uni.authentication */
        const val CREATE = "/appserver/api/destination/create"
        /** POST /appserver/api/destination/weChatShared · micro.cn.com.uni.authentication */
        const val WECHATSHARED = "/appserver/api/destination/weChatShared"
    }

    /** 设备（14 条） */
    object Device {
        /** POST /api/device/getOtaUpgradeProcess · micro.cn.com.uni.authentication */
        const val GETOTAUPGRADEPROCESS = "/api/device/getOtaUpgradeProcess"
        /** POST /api/device/getTboxUpdatePackage · micro.cn.com.uni.authentication */
        const val GETTBOXUPDATEPACKAGE = "/api/device/getTboxUpdatePackage"
        /** POST /api/device/getUpdatePackage · micro.cn.com.uni.authentication */
        const val GETUPDATEPACKAGE = "/api/device/getUpdatePackage"
        /** POST /api/device/tboxUpdatePackageDownload · micro.cn.com.uni.authentication */
        const val TBOXUPDATEPACKAGEDOWNLOAD = "/api/device/tboxUpdatePackageDownload"
        /** POST /api/device/tboxUpdatePackageInstall · micro.cn.com.uni.authentication */
        const val TBOXUPDATEPACKAGEINSTALL = "/api/device/tboxUpdatePackageInstall"
        /** POST /api/device/updatePackageInstall · micro.cn.com.uni.authentication */
        const val UPDATEPACKAGEINSTALL = "/api/device/updatePackageInstall"
        /** GET /app2/api/device/check · micro.cn.com.uni.authentication */
        const val CHECK = "/app2/api/device/check"
        /** POST /app2/api/device/upload · micro.cn.com.uni.authentication */
        const val UPLOAD = "/app2/api/device/upload"
        /** POST /appserver/api/device/getDeviceInfoByVin · micro.cn.com.uni.authentication */
        const val GETDEVICEINFOBYVIN = "/appserver/api/device/getDeviceInfoByVin"
        /** POST /appserver/api/device/getDeviceListByCarId · micro.cn.com.uni.authentication */
        const val GETDEVICELISTBYCARID = "/appserver/api/device/getDeviceListByCarId"
        /** POST /appserver/api/device/getDeviceListByCarIdWithHu · micro.cn.com.uni.authentication */
        const val GETDEVICELISTBYCARIDWITHHU = "/appserver/api/device/getDeviceListByCarIdWithHu"
        /** GET /appserver/api/device/getEnCodeTerminalWifiSetting · micro.cn.com.uni.authentication */
        const val GETENCODETERMINALWIFISETTING = "/appserver/api/device/getEnCodeTerminalWifiSetting"
        /** POST /appserver/api/device/getTerminalWifiSetting · micro.cn.com.uni.authentication */
        const val GETTERMINALWIFISETTING = "/appserver/api/device/getTerminalWifiSetting"
        /** POST /appserver/api/device/unbind · micro.cn.com.uni.authentication */
        const val UNBIND = "/appserver/api/device/unbind"
    }

    /** dg（4 条） */
    object Dg {
        /** POST /dg/app/api/check/details · micro.cn.com.uni.cartestNew */
        const val DETAILS = "/dg/app/api/check/details"
        /** POST /dg/app/api/check/list · micro.cn.com.uni.cartestNew */
        const val LIST = "/dg/app/api/check/list"
        /** GET /dg/app/api/check/pressure-health · micro.cn.com.uni.authentication */
        const val PRESSURE_HEALTH = "/dg/app/api/check/pressure-health"
        /** POST /dg/app/api/check/result · micro.cn.com.uni.authentication */
        const val RESULT = "/dg/app/api/check/result"
    }

    /** 驾驶中心（10 条） */
    object DriverCenter {
        /** POST /driverCenter/etc/app/api/getCmdResult · DevApp */
        const val GETCMDRESULT = "/driverCenter/etc/app/api/getCmdResult"
        /** POST /driverCenter/etc/app/api/queryEtcShowFlag · micro.cn.com.uni.carList */
        const val QUERYETCSHOWFLAG = "/driverCenter/etc/app/api/queryEtcShowFlag"
        /** GET /driverCenter/etc/app/api/queryEtcStatus · micro.cn.com.uni.carList */
        const val QUERYETCSTATUS = "/driverCenter/etc/app/api/queryEtcStatus"
        /** POST /driverCenter/etc/app/api/sendMsgVersionTwo · DevApp */
        const val SENDMSGVERSIONTWO = "/driverCenter/etc/app/api/sendMsgVersionTwo"
        /** POST /driverCenter/etc/app/api/signVersionTwo · DevApp */
        const val SIGNVERSIONTWO = "/driverCenter/etc/app/api/signVersionTwo"
        /** POST /driverCenter/etc/app/api/smsCode · DevApp */
        const val SMSCODE = "/driverCenter/etc/app/api/smsCode"
        /** POST /driverCenter/etc/app/api/submitOrder · DevApp */
        const val SUBMITORDER = "/driverCenter/etc/app/api/submitOrder"
        /** POST /driverCenter/etc/credential/getCredentialInfo · DevApp */
        const val GETCREDENTIALINFO = "/driverCenter/etc/credential/getCredentialInfo"
        /** POST /driverCenter/etc/credential/save · DevApp */
        const val SAVE = "/driverCenter/etc/credential/save"
        /** POST /driverCenter/etc/uploadImg · DevApp */
        const val UPLOADIMG = "/driverCenter/etc/uploadImg"
    }

    /** 电子围栏（3 条） */
    object Fence {
        /** POST /appserver/api/fence/cancelFenceNew · micro.cn.com.uni.authentication */
        const val CANCELFENCENEW = "/appserver/api/fence/cancelFenceNew"
        /** POST /appserver/api/fence/getFencelist · micro.cn.com.uni.authentication */
        const val GETFENCELIST = "/appserver/api/fence/getFencelist"
        /** POST /appserver/api/fence/setFenceNew · micro.cn.com.uni.authentication */
        const val SETFENCENEW = "/appserver/api/fence/setFenceNew"
    }

    /** 文件/媒体（11 条） */
    object File {
        /** GET /app2/api/file/clear-take-photo · micro.cn.com.uni.remotePhoto */
        const val CLEAR_TAKE_PHOTO = "/app2/api/file/clear-take-photo"
        /** GET /app2/api/file/cloud · micro.cn.com.uni.cloudCar */
        const val CLOUD = "/app2/api/file/cloud"
        /** GET /app2/api/file/delete · micro.cn.com.uni.cloudCar */
        const val DELETE = "/app2/api/file/delete"
        /** GET /app2/api/file/download · micro.cn.com.uni.authentication */
        const val DOWNLOAD = "/app2/api/file/download"
        /** GET /app2/api/file/get-upload-url · micro.cn.com.uni.authentication */
        const val GET_UPLOAD_URL = "/app2/api/file/get-upload-url"
        /** GET /app2/api/file/info · micro.cn.com.uni.cloudCar */
        const val INFO = "/app2/api/file/info"
        /** POST /app2/api/file/register · micro.cn.com.uni.cloudCar */
        const val REGISTER = "/app2/api/file/register"
        /** POST /appserver/api/file/deleteByUserIdAndCarId · micro.cn.com.uni.remotePhoto */
        const val DELETEBYUSERIDANDCARID = "/appserver/api/file/deleteByUserIdAndCarId"
        /** POST /appserver/api/file/getMediaFilesByTaskId · micro.cn.com.uni.remotePhoto */
        const val GETMEDIAFILESBYTASKID = "/appserver/api/file/getMediaFilesByTaskId"
        /** POST /appserver/api/file/getMediaFilesByUserIdAndCarId · micro.cn.com.uni.remotePhoto */
        const val GETMEDIAFILESBYUSERIDANDCARID = "/appserver/api/file/getMediaFilesByUserIdAndCarId"
        /** POST /appserver/api/file/removeFileByRecordIds · micro.cn.com.uni.remotePhoto */
        const val REMOVEFILEBYRECORDIDS = "/appserver/api/file/removeFileByRecordIds"
    }

    /** fmto（6 条） */
    object Fmto {
        /** GET /app-apigw/fmto/api/v3.1/maintain/app/carConfig · micro.cn.com.uni.maintainNew */
        const val CARCONFIG = "/app-apigw/fmto/api/v3.1/maintain/app/carConfig"
        /** GET /app-apigw/fmto/api/v3.1/maintain/check · micro.cn.com.uni.authentication */
        const val CHECK = "/app-apigw/fmto/api/v3.1/maintain/check"
        /** GET /app-apigw/fmto/api/v3.1/maintain/item · micro.cn.com.uni.maintainNew */
        const val ITEM = "/app-apigw/fmto/api/v3.1/maintain/item"
        /** GET /app-apigw/fmto/api/v3.1/maintain/manual · micro.cn.com.uni.authentication */
        const val MANUAL = "/app-apigw/fmto/api/v3.1/maintain/manual"
        /** GET /app-apigw/fmto/api/v3.1/maintain/records/create · micro.cn.com.uni.maintainNew */
        const val CREATE = "/app-apigw/fmto/api/v3.1/maintain/records/create"
        /** POST /app-apigw/fmto/api/v3.1/maintain/records/update · micro.cn.com.uni.maintainNew */
        const val UPDATE = "/app-apigw/fmto/api/v3.1/maintain/records/update"
    }

    /** free（1 条） */
    object Free {
        /** POST /appserver/api/free/getTopUser · micro.cn.com.uni.authentication */
        const val GETTOPUSER = "/appserver/api/free/getTopUser"
    }

    /** 售后服务（4 条） */
    object Huservice {
        /** GET /appserver/api/huservice/deleteOrder · micro.cn.com.uni.authentication */
        const val DELETEORDER = "/appserver/api/huservice/deleteOrder"
        /** GET /appserver/api/huservice/orderDetails · micro.cn.com.uni.authentication */
        const val ORDERDETAILS = "/appserver/api/huservice/orderDetails"
        /** POST /appserver/api/huservice/purchaseGoods · micro.cn.com.uni.authentication */
        const val PURCHASEGOODS = "/appserver/api/huservice/purchaseGoods"
        /** POST /appserver/api/huservice/queryPointBalance · micro.cn.com.uni.authentication */
        const val QUERYPOINTBALANCE = "/appserver/api/huservice/queryPointBalance"
    }

    /** im（1 条） */
    object Im {
        /** POST /appserver/api/im/userAdd · micro.cn.com.uni.authentication */
        const val USERADD = "/appserver/api/im/userAdd"
    }

    /** 首页（1 条） */
    object Index {
        /** POST /appserver/api/index/getCarData · micro.cn.com.uni.authentication */
        const val GETCARDATA = "/appserver/api/index/getCarData"
    }

    /** 消息（7 条） */
    object Information {
        /** POST /appserver/api/information/deleteInfoByTime · micro.cn.com.uni.carMessage */
        const val DELETEINFOBYTIME = "/appserver/api/information/deleteInfoByTime"
        /** POST /appserver/api/information/deleteInfoByTrackIds · micro.cn.com.uni.carMessage */
        const val DELETEINFOBYTRACKIDS = "/appserver/api/information/deleteInfoByTrackIds"
        /** GET /appserver/api/information/getAllLatestInfo · micro.cn.com.uni.carMessage */
        const val GETALLLATESTINFO = "/appserver/api/information/getAllLatestInfo"
        /** POST /appserver/api/information/getUnReadInfoNumber · micro.cn.com.uni.authentication */
        const val GETUNREADINFONUMBER = "/appserver/api/information/getUnReadInfoNumber"
        /** POST /appserver/api/information/pageReceiverInfo · micro.cn.com.uni.carMessage */
        const val PAGERECEIVERINFO = "/appserver/api/information/pageReceiverInfo"
        /** POST /appserver/api/information/updateInformationStatus · micro.cn.com.uni.carMessage */
        const val UPDATEINFORMATIONSTATUS = "/appserver/api/information/updateInformationStatus"
        /** GET /appserver/api/information/updateReadStatusByTime · micro.cn.com.uni.carMessage */
        const val UPDATEREADSTATUSBYTIME = "/appserver/api/information/updateReadStatusByTime"
    }

    /** insurance（1 条） */
    object Insurance {
        /** POST /appserver/api/insurance/getList · micro.cn.com.uni.authentication */
        const val GETLIST = "/appserver/api/insurance/getList"
    }

    /** 智能（5 条） */
    object Intelligence {
        /** POST /appserver/api/intelligence/getAnswerNew · micro.cn.com.uni.authentication */
        const val GETANSWERNEW = "/appserver/api/intelligence/getAnswerNew"
        /** POST /appserver/api/intelligence/getEvaluation · micro.cn.com.uni.authentication */
        const val GETEVALUATION = "/appserver/api/intelligence/getEvaluation"
        /** GET /appserver/api/intelligence/getIncallData · micro.cn.com.uni.authentication */
        const val GETINCALLDATA = "/appserver/api/intelligence/getIncallData"
        /** POST /appserver/api/intelligence/getNoAnswer · micro.cn.com.uni.authentication */
        const val GETNOANSWER = "/appserver/api/intelligence/getNoAnswer"
        /** GET /appserver/api/intelligence/xiaoanHomePageCollocation · micro.cn.com.uni.authentication */
        const val XIAOANHOMEPAGECOLLOCATION = "/appserver/api/intelligence/xiaoanHomePageCollocation"
    }

    /** jd（1 条） */
    object Jd {
        /** POST /appserver/api/jd/activeAndBindDevice · micro.cn.com.uni.authentication */
        const val ACTIVEANDBINDDEVICE = "/appserver/api/jd/activeAndBindDevice"
    }

    /** maintenance（1 条） */
    object Maintenance {
        /** POST /appserver/api/maintenance/delete · micro.cn.com.uni.authentication */
        const val DELETE = "/appserver/api/maintenance/delete"
    }

    /** 商城（9 条） */
    object Mall {
        /** GET /app2/api/mall/agent-list · micro.cn.com.uni.authentication */
        const val AGENT_LIST = "/app2/api/mall/agent-list"
        /** GET /app2/api/mall/digital/balance · micro.cn.com.uni.ushare */
        const val BALANCE = "/app2/api/mall/digital/balance"
        /** GET /app2/api/mall/digital/balance/app · micro.cn.com.uni.authentication */
        const val APP = "/app2/api/mall/digital/balance/app"
        /** GET /app2/api/mall/digital/goods · micro.cn.com.uni.ushare */
        const val GOODS = "/app2/api/mall/digital/goods"
        /** GET /app2/api/mall/digital/goods/detail · micro.cn.com.uni.ushare */
        const val DETAIL = "/app2/api/mall/digital/goods/detail"
        /** GET /app2/api/mall/digital/orders · micro.cn.com.uni.ushare */
        const val ORDERS = "/app2/api/mall/digital/orders"
        /** GET /app2/api/mall/digital/orders/detail · micro.cn.com.uni.authentication */
        const val DETAIL_2 = "/app2/api/mall/digital/orders/detail"
        /** GET /app2/api/mall/getPayInfo · micro.cn.com.uni.authentication */
        const val GETPAYINFO = "/app2/api/mall/getPayInfo"
        /** GET /app2/api/mall/order-cancel · micro.cn.com.uni.authentication */
        const val ORDER_CANCEL = "/app2/api/mall/order-cancel"
    }

    /** manual（2 条） */
    object Manual {
        /** POST /appserver/api/manual/getAllManualNew · micro.cn.com.uni.authentication */
        const val GETALLMANUALNEW = "/appserver/api/manual/getAllManualNew"
        /** POST /appserver/api/manual/getMyManualNew · micro.cn.com.uni.authentication */
        const val GETMYMANUALNEW = "/appserver/api/manual/getMyManualNew"
    }

    /** mt（14 条） */
    object Mt {
        /** POST /mt/uc/api/maintenance/delete · micro.cn.com.uni.maintainNew */
        const val DELETE = "/mt/uc/api/maintenance/delete"
        /** GET /mt/uc/api/maintenance/history · micro.cn.com.uni.maintainNew */
        const val HISTORY = "/mt/uc/api/maintenance/history"
        /** GET /mt/uc/api/maintenance/next · micro.cn.com.uni.maintainNew */
        const val NEXT = "/mt/uc/api/maintenance/next"
        /** GET /mt/uc/api/maintenance/selectInitItem · micro.cn.com.uni.maintainNew */
        const val SELECTINITITEM = "/mt/uc/api/maintenance/selectInitItem"
        /** GET /mt/uc/api/trade/date · micro.cn.com.uni.authentication */
        const val DATE = "/mt/uc/api/trade/date"
        /** GET /mt/uc/api/trade/dealer/adviser · micro.cn.com.uni.authentication */
        const val ADVISER = "/mt/uc/api/trade/dealer/adviser"
        /** GET /mt/uc/api/trade/dealer/list · micro.cn.com.uni.authentication */
        const val LIST = "/mt/uc/api/trade/dealer/list"
        /** GET /mt/uc/api/trade/list · micro.cn.com.uni.authentication */
        const val LIST_2 = "/mt/uc/api/trade/list"
        /** POST /mt/uc/api/trade/lock · micro.cn.com.uni.authentication */
        const val LOCK = "/mt/uc/api/trade/lock"
        /** POST /mt/uc/api/trade/order · micro.cn.com.uni.authentication */
        const val ORDER = "/mt/uc/api/trade/order"
        /** POST /mt/uc/api/trade/order/cancel · micro.cn.com.uni.authentication */
        const val CANCEL = "/mt/uc/api/trade/order/cancel"
        /** GET /mt/uc/api/trade/order/detail · micro.cn.com.uni.authentication */
        const val DETAIL = "/mt/uc/api/trade/order/detail"
        /** GET /mt/uc/api/trade/order/list · micro.cn.com.uni.authentication */
        const val LIST_3 = "/mt/uc/api/trade/order/list"
        /** GET /mt/uc/api/trade/time · micro.cn.com.uni.authentication */
        const val TIME = "/mt/uc/api/trade/time"
    }

    /** oauth（4 条） */
    object Oauth {
        /** POST /appserver/api/oauth/wt/getBindStaus · micro.cn.com.uni.authentication */
        const val GETBINDSTAUS = "/appserver/api/oauth/wt/getBindStaus"
        /** POST /oauth/api/tencent_aic/cancelQrCodeOauth · micro.cn.com.uni.tencentCar */
        const val CANCELQRCODEOAUTH = "/oauth/api/tencent_aic/cancelQrCodeOauth"
        /** POST /oauth/api/tencent_aic/confirmLogin · micro.cn.com.uni.authentication */
        const val CONFIRMLOGIN = "/oauth/api/tencent_aic/confirmLogin"
        /** POST /oauth/token · micro.cn.com.uni.authentication */
        const val TOKEN = "/oauth/token"
    }

    /** 登录（1 条） */
    object Oauth2login {
        /** POST /app2/api/oauth2login/token/stageOne · micro.cn.com.uni.cubeScenePro */
        const val STAGEONE = "/app2/api/oauth2login/token/stageOne"
    }

    /** ocr（1 条） */
    object Ocr {
        /** POST /app2/api/ocr/recognizeGeneralInvoice · micro.cn.com.uni.authentication */
        const val RECOGNIZEGENERALINVOICE = "/app2/api/ocr/recognizeGeneralInvoice"
    }

    /** open（1 条） */
    object Open {
        /** POST /open/api/v2/car/control/notify_nav · micro.cn.com.uni.authentication */
        const val NOTIFY_NAV = "/open/api/v2/car/control/notify_nav"
    }

    /** 开放服务（3 条） */
    object OpenService {
        /** POST /openService/oscarcontrol/car/api/V2/carControl · micro.cn.com.uni.carList */
        const val CARCONTROL = "/openService/oscarcontrol/car/api/V2/carControl"
        /** GET /openService/oscarcontrol/car/api/V2/getTaskIdResult · micro.cn.com.uni.carList */
        const val GETTASKIDRESULT = "/openService/oscarcontrol/car/api/V2/getTaskIdResult"
        /** GET /openService/oscarcontrol/car/api/car-condition-map/query · micro.cn.com.uni.carList */
        const val QUERY = "/openService/oscarcontrol/car/api/car-condition-map/query"
    }

    /** optimized（1 条） */
    object Optimized {
        /** POST /app2/api/v3/optimized/user/cars-search · micro.cn.com.uni.carList */
        const val CARS_SEARCH = "/app2/api/v3/optimized/user/cars-search"
    }

    /** orchestrate（1 条） */
    object Orchestrate {
        /** GET /app-apigw/orchestrate/api/smart-trip/vehicle/v1.0/list · micro.cn.com.uni.oneButtonStart */
        const val LIST = "/app-apigw/orchestrate/api/smart-trip/vehicle/v1.0/list"
    }

    /** OTA（18 条） */
    object Ota {
        /** GET /app2/api/ota/appointment-upgrade · micro.cn.com.uni.remoteUpgrade */
        const val APPOINTMENT_UPGRADE = "/app2/api/ota/appointment-upgrade"
        /** GET /app2/api/ota/get-appointment-upgrade-record · micro.cn.com.uni.remoteUpgradeV2 */
        const val GET_APPOINTMENT_UPGRADE_RECORD = "/app2/api/ota/get-appointment-upgrade-record"
        /** GET /app2/api/ota/get-order-result · micro.cn.com.uni.remoteUpgrade */
        const val GET_ORDER_RESULT = "/app2/api/ota/get-order-result"
        /** GET /app2/api/ota/get-upgrade-detail · micro.cn.com.uni.carList */
        const val GET_UPGRADE_DETAIL = "/app2/api/ota/get-upgrade-detail"
        /** POST /appserver/api/ota/clients/cancelOrderUpgrade · micro.cn.com.uni.authentication */
        const val CANCELORDERUPGRADE = "/appserver/api/ota/clients/cancelOrderUpgrade"
        /** POST /appserver/api/ota/clients/editOrderUpgradeTime · micro.cn.com.uni.authentication */
        const val EDITORDERUPGRADETIME = "/appserver/api/ota/clients/editOrderUpgradeTime"
        /** POST /appserver/api/ota/clients/getLatestOrderHistoryRecord · micro.cn.com.uni.authentication */
        const val GETLATESTORDERHISTORYRECORD = "/appserver/api/ota/clients/getLatestOrderHistoryRecord"
        /** POST /appserver/api/ota/clients/getOrderUpgrade · micro.cn.com.uni.authentication */
        const val GETORDERUPGRADE = "/appserver/api/ota/clients/getOrderUpgrade"
        /** POST /appserver/api/ota/clients/getRemoteUpgradeList · micro.cn.com.uni.authentication */
        const val GETREMOTEUPGRADELIST = "/appserver/api/ota/clients/getRemoteUpgradeList"
        /** POST /appserver/api/ota/clients/getUpgradeInfo · micro.cn.com.uni.authentication */
        const val GETUPGRADEINFO = "/appserver/api/ota/clients/getUpgradeInfo"
        /** POST /appserver/api/ota/clients/immediateInstall · micro.cn.com.uni.authentication */
        const val IMMEDIATEINSTALL = "/appserver/api/ota/clients/immediateInstall"
        /** POST /appserver/api/ota/clients/orderUpgrade · micro.cn.com.uni.authentication */
        const val ORDERUPGRADE = "/appserver/api/ota/clients/orderUpgrade"
        /** POST /ota/api/clients/apk/info · micro.cn.com.uni.authentication */
        const val INFO = "/ota/api/clients/apk/info"
        /** POST /ota/api/clients/apk/versionFeature · micro.cn.com.uni.authentication */
        const val VERSIONFEATURE = "/ota/api/clients/apk/versionFeature"
        /** POST /ota/api/clients/apps/download · micro.cn.com.uni.authentication */
        const val DOWNLOAD = "/ota/api/clients/apps/download"
        /** POST /ota/api/clients/apps/modules · micro.cn.com.uni.authentication */
        const val MODULES = "/ota/api/clients/apps/modules"
        /** POST /ota/api/clients/apps/validate · micro.cn.com.uni.authentication */
        const val VALIDATE = "/ota/api/clients/apps/validate"
        /** POST /ota/api/clients/modules/download · micro.cn.com.uni.authentication */
        const val DOWNLOAD_2 = "/ota/api/clients/modules/download"
    }

    /** pay（1 条） */
    object Pay {
        /** GET /app2/api/pay/resource-list · micro.cn.com.uni.remoteAnswer */
        const val RESOURCE_LIST = "/app2/api/pay/resource-list"
    }

    /** pin（2 条） */
    object Pin {
        /** POST /app2/api/v2/pin/get-pin-set · micro.cn.com.uni.carList */
        const val GET_PIN_SET = "/app2/api/v2/pin/get-pin-set"
        /** GET /app2/api/v2/pin/update-pin-set · micro.cn.com.uni.carList */
        const val UPDATE_PIN_SET = "/app2/api/v2/pin/update-pin-set"
    }

    /** 协议（1 条） */
    object Protocol {
        /** POST /app2/api/protocol/query-empower-info · micro.cn.com.uni.authentication */
        const val QUERY_EMPOWER_INFO = "/app2/api/protocol/query-empower-info"
    }

    /** qp（1 条） */
    object Qp {
        /** POST /app2/api/qp/star · micro.cn.com.uni.authentication */
        const val STAR = "/app2/api/qp/star"
    }

    /** rank（1 条） */
    object Rank {
        /** POST /appserver/api/rank/getRankList · micro.cn.com.uni.authentication */
        const val GETRANKLIST = "/appserver/api/rank/getRankList"
    }

    /** 实名认证（18 条） */
    object RealNameAuth {
        /** POST /app2/api/v2/real-name-auth/bind · micro.cn.com.uni.authentication */
        const val BIND = "/app2/api/v2/real-name-auth/bind"
        /** GET /app2/api/v2/real-name-auth/check-car · micro.cn.com.uni.authentication */
        const val CHECK_CAR = "/app2/api/v2/real-name-auth/check-car"
        /** POST /app2/api/v2/real-name-auth/check-ticket · micro.cn.com.uni.authentication */
        const val CHECK_TICKET = "/app2/api/v2/real-name-auth/check-ticket"
        /** GET /app2/api/v2/real-name-auth/get-live-result · micro.cn.com.uni.authentication */
        const val GET_LIVE_RESULT = "/app2/api/v2/real-name-auth/get-live-result"
        /** POST /app2/api/v2/real-name-auth/get-live-type?token=（原始串含 query） */
        const val GET_LIVE_TYPE = "/app2/api/v2/real-name-auth/get-live-type"
        /** GET /app2/api/v2/real-name-auth/get-supplement-cert-info · micro.cn.com.uni.authentication */
        const val GET_SUPPLEMENT_CERT_INFO = "/app2/api/v2/real-name-auth/get-supplement-cert-info"
        /** GET /app2/api/v2/real-name-auth/get-supplement-list · micro.cn.com.uni.authentication */
        const val GET_SUPPLEMENT_LIST = "/app2/api/v2/real-name-auth/get-supplement-list"
        /** GET /app2/api/v2/real-name-auth/get-supplement-status · micro.cn.com.uni.authentication */
        const val GET_SUPPLEMENT_STATUS = "/app2/api/v2/real-name-auth/get-supplement-status"
        /** GET /app2/api/v2/real-name-auth/get-text · micro.cn.com.uni.authentication */
        const val GET_TEXT = "/app2/api/v2/real-name-auth/get-text"
        /** POST /app2/api/v2/real-name-auth/supplement-real-name · micro.cn.com.uni.authentication */
        const val SUPPLEMENT_REAL_NAME = "/app2/api/v2/real-name-auth/supplement-real-name"
        /** POST /app2/api/v2/real-name-auth/unbind-second-car · micro.cn.com.uni.authentication */
        const val UNBIND_SECOND_CAR = "/app2/api/v2/real-name-auth/unbind-second-car"
        /** GET /app2/api/v3/real-name-auth/filedown/ · dist */
        const val FILEDOWN = "/app2/api/v3/real-name-auth/filedown/"
        /** GET /app2/api/v3/real-name-auth/getLiveRes · dist */
        const val GETLIVERES = "/app2/api/v3/real-name-auth/getLiveRes"
        /** POST /app2/api/v3/real-name-auth/getLivingCheckUrl?token=（原始串含 query） */
        const val GETLIVINGCHECKURL = "/app2/api/v3/real-name-auth/getLivingCheckUrl"
        /** GET /app2/api/v3/real-name-auth/getProtocol · dist */
        const val GETPROTOCOL = "/app2/api/v3/real-name-auth/getProtocol"
        /** GET /app2/api/v3/real-name-auth/getRealNameRecord · dist */
        const val GETREALNAMERECORD = "/app2/api/v3/real-name-auth/getRealNameRecord"
        /** GET /app2/api/v3/real-name-auth/vinCheck · dist */
        const val VINCHECK = "/app2/api/v3/real-name-auth/vinCheck"
        /** GET /app2/api/v3/real-name-auth/vinCheckSecondHand · dist */
        const val VINCHECKSECONDHAND = "/app2/api/v3/real-name-auth/vinCheckSecondHand"
    }

    /** realname（1 条） */
    object Realname {
        /** POST /app2/api/realname/bind · micro.cn.com.uni.authentication */
        const val BIND = "/app2/api/realname/bind"
    }

    /** 后装蓝牙（1 条） */
    object RearBluetooth {
        /** POST /app2/api/rear-bluetooth/bind-bluetooth-key · micro.cn.com.uni.keDaKey */
        const val BIND_BLUETOOTH_KEY = "/app2/api/rear-bluetooth/bind-bluetooth-key"
    }

    /** 静态资源（2 条） */
    object Resource {
        /** GET /app2/api/resource/detail · micro.cn.com.uni.cubeScene */
        const val DETAIL = "/app2/api/resource/detail"
        /** GET /app2/api/resource/list · micro.cn.com.uni.authentication */
        const val LIST = "/app2/api/resource/list"
    }

    /** 场景脚本（25 条） */
    object Script {
        /** POST /app2/api/v2/script/add · micro.cn.com.uni.authentication */
        const val ADD = "/app2/api/v2/script/add"
        /** POST /app2/api/v2/script/addOrUpdate · micro.cn.com.uni.cubeScene */
        const val ADDORUPDATE = "/app2/api/v2/script/addOrUpdate"
        /** POST /app2/api/v2/script/addorupdate · micro.cn.com.uni.authentication */
        const val ADDORUPDATE_2 = "/app2/api/v2/script/addorupdate"
        /** POST /app2/api/v2/script/batchDel · micro.cn.com.uni.cubeScenePro */
        const val BATCHDEL = "/app2/api/v2/script/batchDel"
        /** GET /app2/api/v2/script/capacity · micro.cn.com.uni.authentication */
        const val CAPACITY = "/app2/api/v2/script/capacity"
        /** GET /app2/api/v2/script/cmd/tree · micro.cn.com.uni.cubeScene */
        const val TREE = "/app2/api/v2/script/cmd/tree"
        /** POST /app2/api/v2/script/copyFromSys · micro.cn.com.uni.cubeScenePro */
        const val COPYFROMSYS = "/app2/api/v2/script/copyFromSys"
        /** POST /app2/api/v2/script/del · micro.cn.com.uni.authentication */
        const val DEL = "/app2/api/v2/script/del"
        /** POST /app2/api/v2/script/edit · micro.cn.com.uni.authentication */
        const val EDIT = "/app2/api/v2/script/edit"
        /** POST /app2/api/v2/script/enable · micro.cn.com.uni.authentication */
        const val ENABLE = "/app2/api/v2/script/enable"
        /** GET /app2/api/v2/script/event/tree · micro.cn.com.uni.cubeScene */
        const val TREE_2 = "/app2/api/v2/script/event/tree"
        /** POST /app2/api/v2/script/get-describe-model · micro.cn.com.uni.authentication */
        const val GET_DESCRIBE_MODEL = "/app2/api/v2/script/get-describe-model"
        /** POST /app2/api/v2/script/myList · micro.cn.com.uni.cubeScene */
        const val MYLIST = "/app2/api/v2/script/myList"
        /** POST /app2/api/v2/script/mylist · micro.cn.com.uni.authentication */
        const val MYLIST_2 = "/app2/api/v2/script/mylist"
        /** POST /app2/api/v2/script/order · micro.cn.com.uni.cubeScene */
        const val ORDER = "/app2/api/v2/script/order"
        /** POST /app2/api/v2/script/orderby · micro.cn.com.uni.authentication */
        const val ORDERBY = "/app2/api/v2/script/orderby"
        /** POST /app2/api/v2/script/params · micro.cn.com.uni.authentication */
        const val PARAMS = "/app2/api/v2/script/params"
        /** GET /app2/api/v2/script/properties/dynamic/tree · micro.cn.com.uni.cubeScene */
        const val TREE_3 = "/app2/api/v2/script/properties/dynamic/tree"
        /** POST /app2/api/v2/script/setAuto · micro.cn.com.uni.cubeScenePro */
        const val SETAUTO = "/app2/api/v2/script/setAuto"
        /** GET /app2/api/v2/script/specialList · micro.cn.com.uni.cubeScenePro */
        const val SPECIALLIST = "/app2/api/v2/script/specialList"
        /** GET /app2/api/v2/script/sysList · micro.cn.com.uni.cubeScenePro */
        const val SYSLIST = "/app2/api/v2/script/sysList"
        /** POST /app2/api/v2/script/update-description · micro.cn.com.uni.authentication */
        const val UPDATE_DESCRIPTION = "/app2/api/v2/script/update-description"
        /** POST /app2/api/v2/script/updateCheck · micro.cn.com.uni.cubeScene */
        const val UPDATECHECK = "/app2/api/v2/script/updateCheck"
        /** POST /app2/api/v2/script/updateDescription · micro.cn.com.uni.cubeScene */
        const val UPDATEDESCRIPTION = "/app2/api/v2/script/updateDescription"
        /** POST /app2/api/v2/script/updateResp · micro.cn.com.uni.cubeScene */
        const val UPDATERESP = "/app2/api/v2/script/updateResp"
    }

    /** script-card（1 条） */
    object ScriptCard {
        /** POST /app2/api/v2/script-card/updateResp · micro.cn.com.uni.cubeScene */
        const val UPDATERESP = "/app2/api/v2/script-card/updateResp"
    }

    /** 安全（2 条） */
    object Security {
        /** GET /app2/api/security/key · micro.cn.com.uni.authentication */
        const val KEY = "/app2/api/security/key"
        /** GET /app2/api/v2/security/key · dist */
        const val KEY_2 = "/app2/api/v2/security/key"
    }

    /** security-guard（4 条） */
    object SecurityGuard {
        /** POST /app2/api/v2/security-guard/add-accredit · micro.cn.com.uni.securityGuard */
        const val ADD_ACCREDIT = "/app2/api/v2/security-guard/add-accredit"
        /** POST /app2/api/v2/security-guard/get-accredit · micro.cn.com.uni.securityGuard */
        const val GET_ACCREDIT = "/app2/api/v2/security-guard/get-accredit"
        /** POST /app2/api/v2/security-guard/update-accredit · micro.cn.com.uni.securityGuard */
        const val UPDATE_ACCREDIT = "/app2/api/v2/security-guard/update-accredit"
        /** POST /app2/api/v2/security-guard/update-scenario · micro.cn.com.uni.securityGuard */
        const val UPDATE_SCENARIO = "/app2/api/v2/security-guard/update-scenario"
    }

    /** server（1 条） */
    object Server {
        /** GET /app/api/1.0/server/host?loginName=（原始串含 query） */
        const val HOST = "/app/api/1.0/server/host"
    }

    /** share（1 条） */
    object Share {
        /** POST /appserver/api/share/createShare · micro.cn.com.uni.authentication */
        const val CREATESHARE = "/appserver/api/share/createShare"
    }

    /** 商城（24 条） */
    object Shop {
        /** POST /app-apigw/shop/api/v1/app/pay/cycle-pay/agreement-apply · micro.cn.com.uni.newUshare */
        const val AGREEMENT_APPLY = "/app-apigw/shop/api/v1/app/pay/cycle-pay/agreement-apply"
        /** GET /app-apigw/shop/api/v1/app/pay/cycle-pay/check-agreement-condition · micro.cn.com.uni.newUshare */
        const val CHECK_AGREEMENT_CONDITION = "/app-apigw/shop/api/v1/app/pay/cycle-pay/check-agreement-condition"
        /** GET /app-apigw/shop/api/v1/app/pay/cycle-pay/query-agreement-detail · micro.cn.com.uni.newUshare */
        const val QUERY_AGREEMENT_DETAIL = "/app-apigw/shop/api/v1/app/pay/cycle-pay/query-agreement-detail"
        /** GET /app-apigw/shop/api/v1/app/pay/cycle-pay/query-agreement-list · micro.cn.com.uni.newUshare */
        const val QUERY_AGREEMENT_LIST = "/app-apigw/shop/api/v1/app/pay/cycle-pay/query-agreement-list"
        /** POST /app-apigw/shop/api/v1/app/pay/cycle-pay/un-agreement-apply · micro.cn.com.uni.newUshare */
        const val UN_AGREEMENT_APPLY = "/app-apigw/shop/api/v1/app/pay/cycle-pay/un-agreement-apply"
        /** GET /app-apigw/shop/api/v1/app/pay/query-pay-method-by-commercial · micro.cn.com.uni.newUshare */
        const val QUERY_PAY_METHOD_BY_COMMERCIAL = "/app-apigw/shop/api/v1/app/pay/query-pay-method-by-commercial"
        /** GET /app-apigw/shop/api/v1/app/redeem-code/consume · micro.cn.com.uni.serviceMall */
        const val CONSUME = "/app-apigw/shop/api/v1/app/redeem-code/consume"
        /** POST /app-apigw/shop/api/v1/app/rights/carrier-data/balance-list · micro.cn.com.uni.newUshare */
        const val BALANCE_LIST = "/app-apigw/shop/api/v1/app/rights/carrier-data/balance-list"
        /** GET /app2/api/shop/advertise/query-advertise-list · micro.cn.com.uni.serviceMall */
        const val QUERY_ADVERTISE_LIST = "/app2/api/shop/advertise/query-advertise-list"
        /** POST /app2/api/shop/check-rights-by-codes · micro.cn.com.uni.serviceMall */
        const val CHECK_RIGHTS_BY_CODES = "/app2/api/shop/check-rights-by-codes"
        /** GET /app2/api/shop/get-pay-message · micro.cn.com.uni.authentication */
        const val GET_PAY_MESSAGE = "/app2/api/shop/get-pay-message"
        /** GET /app2/api/shop/goods-label/get-label-by-condition · micro.cn.com.uni.serviceMall */
        const val GET_LABEL_BY_CONDITION = "/app2/api/shop/goods-label/get-label-by-condition"
        /** GET /app2/api/shop/goods/goods-check-for-app-version · micro.cn.com.uni.serviceMall */
        const val GOODS_CHECK_FOR_APP_VERSION = "/app2/api/shop/goods/goods-check-for-app-version"
        /** GET /app2/api/shop/list · micro.cn.com.uni.newUshare */
        const val LIST = "/app2/api/shop/list"
        /** POST /app2/api/shop/order-cancel · micro.cn.com.uni.newUshare */
        const val ORDER_CANCEL = "/app2/api/shop/order-cancel"
        /** GET /app2/api/shop/order-delete · micro.cn.com.uni.newUshare */
        const val ORDER_DELETE = "/app2/api/shop/order-delete"
        /** GET /app2/api/shop/order-detail · micro.cn.com.uni.authentication */
        const val ORDER_DETAIL = "/app2/api/shop/order-detail"
        /** GET /app2/api/shop/order-place · micro.cn.com.uni.newUshare */
        const val ORDER_PLACE = "/app2/api/shop/order-place"
        /** GET /app2/api/shop/order-search · micro.cn.com.uni.newUshare */
        const val ORDER_SEARCH = "/app2/api/shop/order-search"
        /** GET /app2/api/shop/query-goods-detail · micro.cn.com.uni.newUshare */
        const val QUERY_GOODS_DETAIL = "/app2/api/shop/query-goods-detail"
        /** GET /app2/api/shop/query-goods-list · micro.cn.com.uni.newUshare */
        const val QUERY_GOODS_LIST = "/app2/api/shop/query-goods-list"
        /** GET /app2/api/shop/redeem-code/detail · micro.cn.com.uni.serviceMall */
        const val DETAIL = "/app2/api/shop/redeem-code/detail"
        /** GET /app2/api/shop/rights/app-skin-rights-list · micro.cn.com.uni.serviceMall */
        const val APP_SKIN_RIGHTS_LIST = "/app2/api/shop/rights/app-skin-rights-list"
        /** POST /app2/api/shop/skin/skin-compound · micro.cn.com.uni.serviceMall */
        const val SKIN_COMPOUND = "/app2/api/shop/skin/skin-compound"
    }

    /** 智能出行（7 条） */
    object SmartTrip {
        /** GET /app2/api/smart-trip/ · micro.cn.com.uni.oneButtonStartCreate */
        const val SMART_TRIP = "/app2/api/smart-trip/"
        /** POST /app2/api/smart-trip/delete/ · micro.cn.com.uni.oneButtonStartCreate */
        const val DELETE = "/app2/api/smart-trip/delete/"
        /** POST /app2/api/smart-trip/enable-status/ · micro.cn.com.uni.oneButtonStartCreate */
        const val ENABLE_STATUS = "/app2/api/smart-trip/enable-status/"
        /** POST /app2/api/smart-trip/execute/ · micro.cn.com.uni.oneButtonStartCreate */
        const val EXECUTE = "/app2/api/smart-trip/execute/"
        /** GET /app2/api/smart-trip/execute/status · micro.cn.com.uni.oneButtonStart */
        const val STATUS = "/app2/api/smart-trip/execute/status"
        /** GET /app2/api/smart-trip/get-history · micro.cn.com.uni.oneButtonStartCreate */
        const val GET_HISTORY = "/app2/api/smart-trip/get-history"
        /** GET /app2/api/smart-trip/list · micro.cn.com.uni.oneButtonStart */
        const val LIST = "/app2/api/smart-trip/list"
    }

    /** 短信（2 条） */
    object Sms {
        /** POST /appserver/api/sms/getImageCode · micro.cn.com.uni.authentication */
        const val GETIMAGECODE = "/appserver/api/sms/getImageCode"
        /** POST /appserver/api/sms/sendVerifyCodeWithImage · micro.cn.com.uni.authentication */
        const val SENDVERIFYCODEWITHIMAGE = "/appserver/api/sms/sendVerifyCodeWithImage"
    }

    /** 门店抽奖（8 条） */
    object StoreLottery {
        /** GET /app2/api/store-lottery/award-list · micro.cn.com.uni.authentication */
        const val AWARD_LIST = "/app2/api/store-lottery/award-list"
        /** GET /app2/api/store-lottery/award-record · micro.cn.com.uni.authentication */
        const val AWARD_RECORD = "/app2/api/store-lottery/award-record"
        /** GET /app2/api/store-lottery/draw · micro.cn.com.uni.authentication */
        const val DRAW = "/app2/api/store-lottery/draw"
        /** GET /app2/api/store-lottery/event-award-record · micro.cn.com.uni.authentication */
        const val EVENT_AWARD_RECORD = "/app2/api/store-lottery/event-award-record"
        /** GET /app2/api/store-lottery/event-list · micro.cn.com.uni.authentication */
        const val EVENT_LIST = "/app2/api/store-lottery/event-list"
        /** GET /app2/api/store-lottery/get-detail · micro.cn.com.uni.authentication */
        const val GET_DETAIL = "/app2/api/store-lottery/get-detail"
        /** GET /app2/api/store-lottery/surplus-times · micro.cn.com.uni.authentication */
        const val SURPLUS_TIMES = "/app2/api/store-lottery/surplus-times"
        /** GET /app2/api/store-lottery/whether-add-times · micro.cn.com.uni.authentication */
        const val WHETHER_ADD_TIMES = "/app2/api/store-lottery/whether-add-times"
    }

    /** third（2 条） */
    object Third {
        /** POST /appserver/api/third/getBindingStatus · micro.cn.com.uni.authentication */
        const val GETBINDINGSTATUS = "/appserver/api/third/getBindingStatus"
        /** POST /appserver/api/third/thirdAcountUnbind · micro.cn.com.uni.authentication */
        const val THIRDACOUNTUNBIND = "/appserver/api/third/thirdAcountUnbind"
    }

    /** 轨迹（7 条） */
    object Trajectory {
        /** GET /app2/api/trajectory/delete · micro.cn.com.uni.drivingTrack */
        const val DELETE = "/app2/api/trajectory/delete"
        /** GET /app2/api/trajectory/detail · micro.cn.com.uni.drivingTrack */
        const val DETAIL = "/app2/api/trajectory/detail"
        /** GET /app2/api/trajectory/drive-experience · micro.cn.com.uni.drivingTrack */
        const val DRIVE_EXPERIENCE = "/app2/api/trajectory/drive-experience"
        /** GET /app2/api/trajectory/enable · micro.cn.com.uni.drivingTrack */
        const val ENABLE = "/app2/api/trajectory/enable"
        /** GET /app2/api/trajectory/list · micro.cn.com.uni.drivingTrack */
        const val LIST = "/app2/api/trajectory/list"
        /** GET /app2/api/trajectory/range-by-date · micro.cn.com.uni.drivingTrack */
        const val RANGE_BY_DATE = "/app2/api/trajectory/range-by-date"
        /** POST /app2/api/trajectory/status · micro.cn.com.uni.drivingTrack */
        const val STATUS = "/app2/api/trajectory/status"
    }

    /** 账号（32 条） */
    object User {
        /** POST /api/user/create · micro.cn.com.uni.authentication */
        const val CREATE = "/api/user/create"
        /** POST /api/user/faceIdDelete · micro.cn.com.uni.authentication */
        const val FACEIDDELETE = "/api/user/faceIdDelete"
        /** POST /api/user/getFaceIdRegisterList · micro.cn.com.uni.authentication */
        const val GETFACEIDREGISTERLIST = "/api/user/getFaceIdRegisterList"
        /** POST /api/user/getReplyStatus · micro.cn.com.uni.authentication */
        const val GETREPLYSTATUS = "/api/user/getReplyStatus"
        /** POST /api/user/getUserTucaoAll · micro.cn.com.uni.authentication */
        const val GETUSERTUCAOALL = "/api/user/getUserTucaoAll"
        /** POST /api/user/login · dist */
        const val LOGIN = "/api/user/login"
        /** POST /api/user/logout · micro.cn.com.uni.authentication */
        const val LOGOUT = "/api/user/logout"
        /** POST /api/user/mobileLogin · micro.cn.com.uni.authentication */
        const val MOBILELOGIN = "/api/user/mobileLogin"
        /** POST /api/user/tucao · micro.cn.com.uni.authentication */
        const val TUCAO = "/api/user/tucao"
        /** POST /api/user/tucaoIsExsit · micro.cn.com.uni.authentication */
        const val TUCAOISEXSIT = "/api/user/tucaoIsExsit"
        /** POST /api/user/tucaoReply · micro.cn.com.uni.authentication */
        const val TUCAOREPLY = "/api/user/tucaoReply"
        /** POST /app2/api/user/cars · micro.cn.com.uni.authentication */
        const val CARS = "/app2/api/user/cars"
        /** GET /app2/api/user/info/by-mobile · micro.cn.com.uni.carList */
        const val BY_MOBILE = "/app2/api/user/info/by-mobile"
        /** POST /app2/api/user/login/code · micro.cn.com.uni.cubeScenePro */
        const val CODE = "/app2/api/user/login/code"
        /** GET /app2/api/v3/user/cars-by-brand-codes · micro.cn.com.uni.authentication */
        const val CARS_BY_BRAND_CODES = "/app2/api/v3/user/cars-by-brand-codes"
        /** GET /app2/api/v3/user/cars-by-brand-codes-paged · micro.cn.com.uni.carList */
        const val CARS_BY_BRAND_CODES_PAGED = "/app2/api/v3/user/cars-by-brand-codes-paged"
        /** POST /appauth/api/v2/user/sercret-login-solid · micro.cn.com.uni.cubeScenePro */
        const val SERCRET_LOGIN_SOLID = "/appauth/api/v2/user/sercret-login-solid"
        /** GET /appserver/api/user/checkCar · micro.cn.com.uni.authentication */
        const val CHECKCAR = "/appserver/api/user/checkCar"
        /** POST /appserver/api/user/checkPhone · micro.cn.com.uni.authentication */
        const val CHECKPHONE = "/appserver/api/user/checkPhone"
        /** POST /appserver/api/user/createStepOne · micro.cn.com.uni.authentication */
        const val CREATESTEPONE = "/appserver/api/user/createStepOne"
        /** POST /appserver/api/user/createStepTwo · micro.cn.com.uni.authentication */
        const val CREATESTEPTWO = "/appserver/api/user/createStepTwo"
        /** POST /appserver/api/user/createStepTwoSecret · micro.cn.com.uni.authentication */
        const val CREATESTEPTWOSECRET = "/appserver/api/user/createStepTwoSecret"
        /** POST /appserver/api/user/deleteBindCarList · micro.cn.com.uni.authentication */
        const val DELETEBINDCARLIST = "/appserver/api/user/deleteBindCarList"
        /** POST /appserver/api/user/findPassword · micro.cn.com.uni.authentication */
        const val FINDPASSWORD = "/appserver/api/user/findPassword"
        /** POST /appserver/api/user/findPasswordStepOne · micro.cn.com.uni.authentication */
        const val FINDPASSWORDSTEPONE = "/appserver/api/user/findPasswordStepOne"
        /** POST /appserver/api/user/findPasswordStepTwo · micro.cn.com.uni.authentication */
        const val FINDPASSWORDSTEPTWO = "/appserver/api/user/findPasswordStepTwo"
        /** POST /appserver/api/user/findPasswordStepTwoSecret · micro.cn.com.uni.authentication */
        const val FINDPASSWORDSTEPTWOSECRET = "/appserver/api/user/findPasswordStepTwoSecret"
        /** POST /appserver/api/user/getBindCarList · micro.cn.com.uni.authentication */
        const val GETBINDCARLIST = "/appserver/api/user/getBindCarList"
        /** POST /appserver/api/user/getUserInfoByToken · DevApp */
        const val GETUSERINFOBYTOKEN = "/appserver/api/user/getUserInfoByToken"
        /** POST /appserver/api/user/unbindCar · micro.cn.com.uni.authentication */
        const val UNBINDCAR = "/appserver/api/user/unbindCar"
        /** POST /appserver/api/user/updatePasswordBytoken · micro.cn.com.uni.authentication */
        const val UPDATEPASSWORDBYTOKEN = "/appserver/api/user/updatePasswordBytoken"
        /** POST /appserver/api/user/updatePhone · micro.cn.com.uni.authentication */
        const val UPDATEPHONE = "/appserver/api/user/updatePhone"
    }

    /** user-profile（2 条） */
    object UserProfile {
        /** GET /app2/api/user-profile/get-profile · micro.cn.com.uni.sentinelMode */
        const val GET_PROFILE = "/app2/api/user-profile/get-profile"
        /** POST /app2/api/user-profile/update-profile · micro.cn.com.uni.sentinelMode */
        const val UPDATE_PROFILE = "/app2/api/user-profile/update-profile"
    }

    /** violation（3 条） */
    object Violation {
        /** POST /appserver/api/violation/getCarWarn · micro.cn.com.uni.authentication */
        const val GETCARWARN = "/appserver/api/violation/getCarWarn"
        /** POST /appserver/api/violation/getCarWarnByAuth · micro.cn.com.uni.authentication */
        const val GETCARWARNBYAUTH = "/appserver/api/violation/getCarWarnByAuth"
        /** POST /appserver/api/violation/getCityList · micro.cn.com.uni.authentication */
        const val GETCITYLIST = "/appserver/api/violation/getCityList"
    }

    /** vot-api-server（2 条） */
    object VotApiServer {
        /** POST /app-apigw/vot-api-server/api/product/getProtocolTypeByCarId · micro.cn.com.uni.authentication */
        const val GETPROTOCOLTYPEBYCARID = "/app-apigw/vot-api-server/api/product/getProtocolTypeByCarId"
        /** POST /app-apigw/vot-api-server/api/v1/logHistory/cmdLogPage · micro.cn.com.uni.controlHistory */
        const val CMDLOGPAGE = "/app-apigw/vot-api-server/api/v1/logHistory/cmdLogPage"
    }

    /** vot-connect-conf-center（1 条） */
    object VotConnectConfCenter {
        /** POST /app-apigw/vot-connect-conf-center/api/device/appGetCarConfFunc · micro.cn.com.uni.authentication */
        const val APPGETCARCONFFUNC = "/app-apigw/vot-connect-conf-center/api/device/appGetCarConfFunc"
    }

    /** vot-vrtm-car-condition（1 条） */
    object VotVrtmCarCondition {
        /** GET /app-apigw/vot-vrtm-car-condition/api/car/condition/latest/get · micro.cn.com.uni.carList */
        const val GET = "/app-apigw/vot-vrtm-car-condition/api/car/condition/latest/get"
    }

    /** 知识库（5 条） */
    object Wiki {
        /** GET /wiki/uc/api/admin/collection/list · micro.cn.com.uni.authentication */
        const val LIST = "/wiki/uc/api/admin/collection/list"
        /** GET /wiki/uc/api/block · micro.cn.com.uni.authentication */
        const val BLOCK = "/wiki/uc/api/block"
        /** GET /wiki/uc/api/block?name=protocol（原始串含 query） */
        const val BLOCK_2 = "/wiki/uc/api/block"
        /** GET /wiki/uc/api/thread/view · micro.cn.com.uni.authentication */
        const val VIEW = "/wiki/uc/api/thread/view"
        /** GET /wiki/uc/api/thread/view?tid=（原始串含 query） */
        const val VIEW_2 = "/wiki/uc/api/thread/view"
    }

}
