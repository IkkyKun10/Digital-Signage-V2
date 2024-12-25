package com.sentuh.dsv2.presenter.ui.event

import android.content.Context
import com.sentuh.dsv2.presenter.ui.state.UrlInputForm

/**
 * @author riezky maisyar
 */

sealed interface SettingFormEvent {
    data object OnClickBtnRegister : SettingFormEvent
    data class OnClickSwitchBtn(val isChecked: Boolean) : SettingFormEvent
    data class OnSaveDelayContent(val delay: String, val context: Context) : SettingFormEvent
    data class OnSaveUrlSignage(val inputForm: UrlInputForm, val context: Context) : SettingFormEvent
    data class OnSaveRegisterAndLoginData(
        val deviceName: String,
        val serialNumber: String,
        val username: String,
        val password: String,
        val context: Context
    ) : SettingFormEvent
    data class OnUpdateUrlUpdateApk(val url: String) : SettingFormEvent
}