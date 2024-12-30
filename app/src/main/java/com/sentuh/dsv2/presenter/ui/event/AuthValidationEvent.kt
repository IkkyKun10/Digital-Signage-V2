package com.sentuh.dsv2.presenter.ui.event

/**
 * @author riezky maisyar
 */

sealed class AuthValidationEvent {
    data object RegisterSuccess : AuthValidationEvent()
    data object SaveLoginRegisterSuccess : AuthValidationEvent()
    data object SaveUrlInputSuccess : AuthValidationEvent()
    data object SaveDelayContentSuccess : AuthValidationEvent()
    data object SaveUrlUpdateApkSuccess : AuthValidationEvent()
    data class SwitchScreenSaverOnClick(val isChecked: Boolean) : AuthValidationEvent()
}