package com.sentuh.dsv2.presenter.ui.event

/**
 * @author riezky maisyar
 */

sealed interface SettingFormEvent {
    data object OnClickBtnRegister : SettingFormEvent
    data class OnClickSwitchBtn(val isChecked: Boolean) : SettingFormEvent
    data object OnSaveDelayContent : SettingFormEvent
    data object OnSaveUrlSignage : SettingFormEvent
    data object OnSaveRegisterAndLoginData : SettingFormEvent
    data object OnUpdateUrlUpdateApk : SettingFormEvent
    data object MigrateBackupData : SettingFormEvent
    data class OnHostUrlChange(val hostUrl: String) : SettingFormEvent
    data class OnUrlWebSocketChange(val urlWebSocket: String) : SettingFormEvent
    data class OnIdContentChange(val idContent: String) : SettingFormEvent
    data class OnIdDeviceChange(val idDevice: String) : SettingFormEvent
    data class OnDelayContentChange(val delayTime: String) : SettingFormEvent
    data class OnUsernameChange(val username: String) : SettingFormEvent
    data class OnPasswordChange(val password: String) : SettingFormEvent
    data class OnDeviceNameChange(val deviceName: String) : SettingFormEvent
    data class OnSerialNumberChange(val serialNumber: String) : SettingFormEvent
    data class OnUpdateUrlUpdateApkNameChange(val url: String) : SettingFormEvent
}