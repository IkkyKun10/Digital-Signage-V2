package com.sentuh.dsv2.presenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sentuh.dsv2.domain.local_persistent.DSignageDataStore
import com.sentuh.dsv2.domain.model.RegisterDevice
import com.sentuh.dsv2.domain.use_case.AuthenticationUseCase
import com.sentuh.dsv2.presenter.ui.event.SettingFormEvent
import com.sentuh.dsv2.presenter.ui.state.DataSettingState
import com.sentuh.dsv2.presenter.ui.state.ErrorMessageState
import com.sentuh.dsv2.presenter.ui.state.LoginFormState
import com.sentuh.dsv2.presenter.ui.state.RegistrationDeviceFormState
import com.sentuh.dsv2.presenter.ui.state.UrlInputForm
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * @author riezky maisyar
 */

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val useCase: AuthenticationUseCase,
    private val dataStore: DSignageDataStore
) : ViewModel() {

    val dataSettingState = combine(
        dataStore.deviceName,
        dataStore.urlHostSignage,
        dataStore.idDevice,
        dataStore.idContent,
        dataStore.username,
        dataStore.webSocketUrl,
        dataStore.screenSaverIsActiveOrNot,
        dataStore.urlDownloadUpdateApk,
        dataStore.delayContentCms
    ) {
        return@combine DataSettingState(
            deviceName = it[0].toString(),
            hostUrl = it[1].toString(),
            idDevice = it[2].toString(),
            idContent = it[3].toString(),
            username = it[4].toString(),
            hostWebSocketUrl = it[5].toString(),
            screenSaverIsActiveOrNot = it[6] as Boolean,
            urlDownloadUpdateApk = it[7].toString(),
            delayContent = it[8].toString()
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(),
        DataSettingState()
    )

    private val _registrationValidateState = MutableStateFlow(
        RegistrationDeviceFormState(
            deviceName = dataSettingState.value.deviceName,
        )
    )
    val registrationValidateState = _registrationValidateState.asStateFlow()

    private val _loginValidateState = MutableStateFlow(
        LoginFormState(
            username = dataSettingState.value.username,
        )
    )
    val loginValidateState = _loginValidateState.asStateFlow()

    private val _errorMessageState = MutableStateFlow(ErrorMessageState())
    val errorMessageState = _errorMessageState.asStateFlow()

    private val validationEventChannel = Channel<ValidationEvent>()
    val validationEvents = validationEventChannel.receiveAsFlow()

    fun onAction(event: SettingFormEvent) {
        when (event) {
            SettingFormEvent.OnClickBtnRegister -> {
                onSubmitRegister()
            }

            is SettingFormEvent.OnClickSwitchBtn -> {
                viewModelScope.launch {
                    dataStore.setScreenSaverIsActiveOrNot(event.isChecked)
                    validationEventChannel.send(ValidationEvent.SwitchScreenSaverOnClick(event.isChecked))
                }
            }

            is SettingFormEvent.OnSaveDelayContent -> {
                viewModelScope.launch {
                    dataStore.setDelayContentCms(event.delay)
                    validationEventChannel.send(ValidationEvent.SaveDelayContentSuccess)
                }
            }

            is SettingFormEvent.OnSaveRegisterAndLoginData -> {
                onSaveRegisterAndLoginData(
                    event.deviceName,
                    event.serialNumber,
                    event.username,
                    event.password,
                )
            }

            is SettingFormEvent.OnUpdateUrlUpdateApk -> {
                viewModelScope.launch {
                    dataStore.setUrlDownloadUpdateApk(event.url)
                    validationEventChannel.send(ValidationEvent.SaveUrlUpdateApkSuccess)
                }
            }

            is SettingFormEvent.OnSaveUrlSignage -> {
                setUrlSignage(event.inputForm)
            }
        }
    }

    private fun onSaveRegisterAndLoginData(
        deviceName: String,
        serialNumber: String,
        username: String,
        password: String,
    ) {
        _registrationValidateState.update {
            it.copy(
                deviceName = deviceName,
                serialNumber = serialNumber
            )
        }
        _loginValidateState.update {
            it.copy(
                username = username,
                password = password
            )
        }

        val deviceNameAndSerialNumberResult = useCase.validateRegistrationExecute(
            RegisterDevice(
                deviceName = registrationValidateState.value.deviceName,
                serialNumber = registrationValidateState.value.serialNumber,
                macAddress = registrationValidateState.value.macAddress,
                wifiLevelDevice = registrationValidateState.value.wifiLevelDevice,
                latitude = registrationValidateState.value.latitude,
                longitude = registrationValidateState.value.longitude,
                totalSpaceDevice = registrationValidateState.value.totalSpaceDevice,
                freeSpaceDevice = registrationValidateState.value.freeSpaceDevice,
                uptime = registrationValidateState.value.uptime
            )
        )

        val usernameResult = useCase.validateUsernameExecute(loginValidateState.value.username)
        val passwordResult = useCase.validatePasswordExecute(loginValidateState.value.password)

        val hasError = listOf(
            deviceNameAndSerialNumberResult,
            usernameResult,
            passwordResult
        ).any { !it.successfull }

        _registrationValidateState.update {
            it.copy(
                deviceNameError = deviceNameAndSerialNumberResult.errorMessage,
                serialNumberError = deviceNameAndSerialNumberResult.errorMessage
            )
        }

        _loginValidateState.update {
            it.copy(
                usernameError = usernameResult.errorMessage,
                passwordError = passwordResult.errorMessage
            )
        }

        if (hasError) { return }

        viewModelScope.launch {
            dataStore.setUsername(username)
            dataStore.setSerialNumber(serialNumber)
            validationEventChannel.send(ValidationEvent.SaveLoginRegisterSuccess)
        }
    }

    private fun onSubmitRegister() {
        val emailResult = useCase.validateUsernameExecute(loginValidateState.value.username)
        val passwordResult = useCase.validatePasswordExecute(loginValidateState.value.password)
        val registrationResult = useCase.validateRegistrationExecute(
            RegisterDevice(
                deviceName = registrationValidateState.value.deviceName,
                serialNumber = registrationValidateState.value.serialNumber,
                macAddress = registrationValidateState.value.macAddress,
                wifiLevelDevice = registrationValidateState.value.wifiLevelDevice,
                latitude = registrationValidateState.value.latitude,
                longitude = registrationValidateState.value.longitude,
                totalSpaceDevice = registrationValidateState.value.totalSpaceDevice,
                freeSpaceDevice = registrationValidateState.value.freeSpaceDevice,
                uptime = registrationValidateState.value.uptime
            )
        )

        val hasError = listOf(
            emailResult,
            passwordResult,
            registrationResult
        ).any { !it.successfull }

        _loginValidateState.update {
            it.copy(
                usernameError = emailResult.errorMessage,
                passwordError = passwordResult.errorMessage
            )
        }

        _registrationValidateState.update {
            it.copy(
                deviceNameError = registrationResult.errorMessage,
                serialNumberError = registrationResult.errorMessage,
            )
        }

        if (hasError) { return }

        viewModelScope.launch {
            validationEventChannel.send(ValidationEvent.RegisterSuccess)
        }
    }

    private fun setUrlSignage(input: UrlInputForm) = viewModelScope.launch {
        val hostCheckResult = useCase.validateHostUrlExecute(input.hostUrl)
        val webSocketCheckResult = useCase.validateWebSocketUrlExecute(input.urlWebSocket)
        val idContentCheckResult = useCase.validateInputIdContentExecute(input.idContent)
        val idDeviceCheckResult = useCase.validateInputIdDeviceExecute(input.idDevice)

        val hasError = listOf(
            hostCheckResult,
            webSocketCheckResult,
            idContentCheckResult,
            idDeviceCheckResult
        ).any { !it.successfull }

        _errorMessageState.update {
            it.copy(
                hostUrlErrorMessage = hostCheckResult.errorMessage,
                urlWebSocketErrorMessage = webSocketCheckResult.errorMessage,
                idContentErrorMessage = idContentCheckResult.errorMessage,
                idDeviceErrorMessage = idDeviceCheckResult.errorMessage
            )
        }

        if (hasError) { return@launch }

        dataStore.setUrlHostSignage(input.hostUrl)
        dataStore.setWebSocketUrl(input.urlWebSocket)
        dataStore.setIdContent(input.idContent)
        dataStore.setIdDevice(input.idDevice)

        validationEventChannel.send(ValidationEvent.SaveUrlInputSuccess)
    }
}

sealed class ValidationEvent {
    data object RegisterSuccess : ValidationEvent()
    data object SaveLoginRegisterSuccess: ValidationEvent()
    data object SaveUrlInputSuccess: ValidationEvent()
    data object SaveDelayContentSuccess: ValidationEvent()
    data object SaveUrlUpdateApkSuccess: ValidationEvent()
    data class SwitchScreenSaverOnClick(val isChecked: Boolean) : ValidationEvent()
}