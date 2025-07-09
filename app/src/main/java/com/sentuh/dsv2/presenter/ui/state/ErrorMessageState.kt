package com.sentuh.dsv2.presenter.ui.state

data class ErrorMessageState(
    val hostUrlErrorMessage: String? = null,
    val urlWebSocketErrorMessage: String? = null,
    val idContentErrorMessage: String? = null,
    val idDeviceErrorMessage: String? = null
)
