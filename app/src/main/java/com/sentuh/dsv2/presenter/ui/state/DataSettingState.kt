package com.sentuh.dsv2.presenter.ui.state

data class DataSettingState(
    val hostUrl: String = "",
    val hostWebSocketUrl: String = "",
    val idDevice: String = "",
    val idContent: String = "",
    val screenSaverIsActiveOrNot: Boolean = false,
    val delayContent: String = "",
    val urlDownloadUpdateApk: String = "",
    val deviceName: String = "",
    val deviceNameError: String? = null,
    val serialNumber: String = "",
    val serialNumberError: String? = null,
    val macAddress: String = "",
    val wifiLevelDevice: String = "",
    val latitude: String = "",
    val longitude: String = "",
    val totalSpaceDevice: String = "",
    val freeSpaceDevice: String = "",
    val uptime: String = "",
    val username: String = "",
    val password: String = "",
    val usernameError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false
)
