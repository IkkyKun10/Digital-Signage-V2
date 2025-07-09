package com.sentuh.dsv2.presenter.ui.state

data class RegistrationDeviceFormState(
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
    val uptime: String = ""
)
