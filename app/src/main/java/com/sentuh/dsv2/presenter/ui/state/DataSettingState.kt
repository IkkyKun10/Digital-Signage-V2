package com.sentuh.dsv2.presenter.ui.state

data class DataSettingState(
    val deviceName: String = "",
    val hostUrl: String = "",
    val hostWebSocketUrl: String = "",
    val idDevice: String = "",
    val idContent: String = "",
    val username: String = "",
    val screenSaverIsActiveOrNot: Boolean = false,
    val delayContent: String = "",
    val urlDownloadUpdateApk: String = ""
)
