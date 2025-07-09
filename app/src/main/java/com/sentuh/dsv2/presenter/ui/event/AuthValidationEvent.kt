package com.sentuh.dsv2.presenter.ui.event

/**
 * @author riezky maisyar
 */

sealed class AuthValidationEvent {
    data class RegisterSuccess(val msg: String) : AuthValidationEvent()
    data object SaveLoginRegisterSuccess : AuthValidationEvent()
    data object SaveUrlInputSuccess : AuthValidationEvent()
    data object SaveDelayContentSuccess : AuthValidationEvent()
    data object SaveUrlUpdateApkSuccess : AuthValidationEvent()
    data class SwitchScreenSaverOnClick(val isChecked: Boolean) : AuthValidationEvent()
    data class MigrateBackupDataSuccess(val message: String) : AuthValidationEvent()

    data class LoginFailed(val msg: String) : AuthValidationEvent()
    data class RegisterFailed(val msg: String) : AuthValidationEvent()
}