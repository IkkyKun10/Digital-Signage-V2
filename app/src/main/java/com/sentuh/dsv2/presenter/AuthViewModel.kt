package com.sentuh.dsv2.presenter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sentuh.dsv2.domain.local_persistent.DSignageDataStore
import com.sentuh.dsv2.domain.model.RegisterDevice
import com.sentuh.dsv2.domain.use_case.AuthenticationUseCase
import com.sentuh.dsv2.presenter.ui.event.SettingFormEvent
import com.sentuh.dsv2.presenter.ui.state.DataSettingState
import com.sentuh.dsv2.presenter.ui.state.ErrorMessageState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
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

    private val deviceNameDS = dataStore.deviceName
    private val urlHostSignageDS = dataStore.urlHostSignage
    private val idDeviceDS = dataStore.idDevice
    private val idContentDS = dataStore.idContent
    private val usernameDS = dataStore.username
    private val webSocketUrlDS = dataStore.webSocketUrl
    private val screenSaverIsActiveOrNotDS = dataStore.screenSaverIsActiveOrNot
    private val urlDownloadUpdateApkDS = dataStore.urlDownloadUpdateApk
    private val delayContentDS = dataStore.delayContentCms

    private val _state = MutableStateFlow(DataSettingState())
    val state get() = _state.asStateFlow()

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
                _state.update { it.copy(screenSaverIsActiveOrNot = event.isChecked) }
                viewModelScope.launch {
                    validationEventChannel.send(ValidationEvent.SwitchScreenSaverOnClick(event.isChecked))
                }
            }

            is SettingFormEvent.OnSaveDelayContent -> {
                viewModelScope.launch {
                    launch {
                        dataStore.setDelayContentCms(state.value.delayContent)
                    }

                    launch {
                        dataStore.setScreenSaverIsActiveOrNot(state.value.screenSaverIsActiveOrNot)
                    }

                    launch {
                        validationEventChannel.send(ValidationEvent.SaveDelayContentSuccess)
                    }
                }
            }

            is SettingFormEvent.OnSaveRegisterAndLoginData -> {
                onSaveRegisterAndLoginData()
            }

            is SettingFormEvent.OnUpdateUrlUpdateApk -> {
                viewModelScope.launch {
                    dataStore.setUrlDownloadUpdateApk(state.value.urlDownloadUpdateApk)
                    validationEventChannel.send(ValidationEvent.SaveUrlUpdateApkSuccess)
                }
            }

            is SettingFormEvent.OnSaveUrlSignage -> {
                saveUrlSignage()
            }

            is SettingFormEvent.OnDelayContentChange -> {
                _state.update { it.copy(delayContent = event.delayTime) }
            }

            is SettingFormEvent.OnDeviceNameChange -> {
                _state.update { it.copy(deviceName = event.deviceName) }
            }

            is SettingFormEvent.OnHostUrlChange -> {
                _state.update { it.copy(hostUrl = event.hostUrl) }
            }

            is SettingFormEvent.OnIdContentChange -> {
                _state.update { it.copy(idContent = event.idContent) }
            }

            is SettingFormEvent.OnIdDeviceChange -> {
                _state.update { it.copy(idDevice = event.idDevice) }
            }

            is SettingFormEvent.OnUrlWebSocketChange -> {
                _state.update { it.copy(hostWebSocketUrl = event.urlWebSocket) }
            }

            is SettingFormEvent.OnPasswordChange -> {
                _state.update {
                    it.copy(password = event.password)
                }
            }

            is SettingFormEvent.OnSerialNumberChange -> {
                _state.update { it.copy(serialNumber = event.serialNumber) }
            }

            is SettingFormEvent.OnUsernameChange -> {
                _state.update { it.copy(username = event.username) }
            }

            is SettingFormEvent.OnUpdateUrlUpdateApkNameChange -> {
                _state.update { it.copy(urlDownloadUpdateApk = event.url) }
            }
        }
    }

    private fun onSaveRegisterAndLoginData() {
        val usernameResult = useCase.validateUsernameExecute(state.value.username)
        val passwordResult = useCase.validatePasswordExecute(state.value.password)
        val deviceNameAndSerialNumberResult = useCase.validateRegistrationExecute(
            RegisterDevice(
                deviceName = state.value.deviceName,
                serialNumber = state.value.serialNumber,
                macAddress = state.value.macAddress,
                wifiLevelDevice = state.value.wifiLevelDevice,
                latitude = state.value.latitude,
                longitude = state.value.longitude,
                totalSpaceDevice = state.value.totalSpaceDevice,
                freeSpaceDevice = state.value.freeSpaceDevice,
                uptime = state.value.uptime
            )
        )

        val hasError = listOf(
            deviceNameAndSerialNumberResult,
            usernameResult,
            passwordResult
        ).any { !it.successfull }

        _state.update {
            it.copy(
                deviceNameError = deviceNameAndSerialNumberResult.errorMessage,
                serialNumberError = deviceNameAndSerialNumberResult.errorMessage,
                usernameError = usernameResult.errorMessage,
                passwordError = passwordResult.errorMessage
            )
        }

        if (hasError) { return }

        viewModelScope.launch {
            launch {
                dataStore.setDeviceName(state.value.deviceName)
            }
            launch {
                dataStore.setUsername(state.value.username)
            }
            launch {
                dataStore.setSerialNumber(state.value.serialNumber)
            }
            launch {
                validationEventChannel.send(ValidationEvent.SaveLoginRegisterSuccess)
            }
        }
    }

    private fun onSubmitRegister() {
        val emailResult = useCase.validateUsernameExecute(state.value.username)
        val passwordResult = useCase.validatePasswordExecute(state.value.password)
        val registrationResult = useCase.validateRegistrationExecute(
            RegisterDevice(
                deviceName = state.value.deviceName,
                serialNumber = state.value.serialNumber,
                macAddress = state.value.macAddress,
                wifiLevelDevice = state.value.wifiLevelDevice,
                latitude = state.value.latitude,
                longitude = state.value.longitude,
                totalSpaceDevice = state.value.totalSpaceDevice,
                freeSpaceDevice = state.value.freeSpaceDevice,
                uptime = state.value.uptime
            )
        )

        val hasError = listOf(
            emailResult,
            passwordResult,
            registrationResult
        ).any { !it.successfull }

        _state.update {
            it.copy(
                usernameError = emailResult.errorMessage,
                passwordError = passwordResult.errorMessage
            )
        }

        _state.update {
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

    private fun saveUrlSignage() {
        val hostCheckResult = useCase.validateHostUrlExecute(state.value.hostUrl)
        val webSocketCheckResult = useCase.validateWebSocketUrlExecute(state.value.hostWebSocketUrl)
        val idContentCheckResult = useCase.validateInputIdContentExecute(state.value.idContent)
        val idDeviceCheckResult = useCase.validateInputIdDeviceExecute(state.value.idDevice)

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

        if (hasError) { return }

        viewModelScope.launch {
            launch {
                dataStore.setUrlHostSignage(state.value.hostUrl)
            }
            launch {
                dataStore.setWebSocketUrl(state.value.hostWebSocketUrl)
            }
            launch {
                dataStore.setIdContent(state.value.idContent)
            }
            launch {
                dataStore.setIdDevice(state.value.idDevice)
            }
            launch {
                validationEventChannel.send(ValidationEvent.SaveUrlInputSuccess)
            }
        }
    }

    init {
        usernameDS
            .distinctUntilChanged()
            .onEach { data ->
            _state.update {
                it.copy(username = data)
            }
        }.launchIn(viewModelScope)

        deviceNameDS
            .distinctUntilChanged()
            .onEach { data ->
            _state.update {
                it.copy(deviceName = data)
            }
        }.launchIn(viewModelScope)

        urlHostSignageDS
            .distinctUntilChanged()
            .onEach { data ->
            _state.update {
                it.copy(hostUrl = data)
            }
        }.launchIn(viewModelScope)

        webSocketUrlDS
            .distinctUntilChanged()
            .onEach { data ->
            _state.update {
                it.copy(hostWebSocketUrl = data)
            }
        }.launchIn(viewModelScope)

        idDeviceDS
            .distinctUntilChanged()
            .onEach { data ->
            _state.update {
                it.copy(idDevice = data)
            }
        }.launchIn(viewModelScope)

        idContentDS
            .distinctUntilChanged()
            .onEach { data ->
            _state.update {
                it.copy(idContent = data)
            }
        }.launchIn(viewModelScope)

        screenSaverIsActiveOrNotDS
            .distinctUntilChanged()
            .onEach { data ->
            _state.update {
                it.copy(screenSaverIsActiveOrNot = data)
            }
        }.launchIn(viewModelScope)

        urlDownloadUpdateApkDS
            .distinctUntilChanged()
            .onEach { data ->
            _state.update {
                it.copy(urlDownloadUpdateApk = data)
            }
        }.launchIn(viewModelScope)

        delayContentDS
            .distinctUntilChanged()
            .onEach { data ->
            _state.update {
                it.copy(delayContent = data)
            }
        }.launchIn(viewModelScope)
    }
}

sealed class ValidationEvent {
    data object RegisterSuccess : ValidationEvent()
    data object SaveLoginRegisterSuccess : ValidationEvent()
    data object SaveUrlInputSuccess : ValidationEvent()
    data object SaveDelayContentSuccess : ValidationEvent()
    data object SaveUrlUpdateApkSuccess : ValidationEvent()
    data class SwitchScreenSaverOnClick(val isChecked: Boolean) : ValidationEvent()
}