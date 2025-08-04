package com.sentuh.dsv2.presenter.ui.screen.setting

import android.annotation.SuppressLint
import android.content.Context
import android.content.Context.WIFI_SERVICE
import android.net.ConnectivityManager
import android.net.LinkAddress
import android.net.wifi.WifiManager
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sentuh.dsv2.data.remote.payload.RegisterPayload
import com.sentuh.dsv2.data.utils.FileUtils
import com.sentuh.dsv2.domain.local_persistent.DSignageDataStore
import com.sentuh.dsv2.domain.model.FormRegisterDevice
import com.sentuh.dsv2.domain.model.migration.ConfigDto
import com.sentuh.dsv2.domain.model.migration.CredentialsDto
import com.sentuh.dsv2.domain.model.migration.DeviceAnalyticsDto
import com.sentuh.dsv2.domain.use_case.AuthenticationUseCase
import com.sentuh.dsv2.presenter.ui.event.AuthValidationEvent
import com.sentuh.dsv2.presenter.ui.event.SettingFormEvent
import com.sentuh.dsv2.presenter.ui.state.DataSettingState
import com.sentuh.dsv2.presenter.ui.state.ErrorMessageState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.File
import java.net.Inet4Address
import javax.inject.Inject
import kotlin.math.roundToLong

/**
 * @author riezky maisyar
 */

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val useCase: AuthenticationUseCase,
    private val dataStore: DSignageDataStore,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val deviceNameDS = dataStore.deviceName
    private val urlHostSignageDS = dataStore.urlHostSignage
    private val idDeviceDS = dataStore.idDevice
    private val idContentDS = dataStore.templateId
    private val usernameDS = dataStore.username
    private val webSocketUrlDS = dataStore.webSocketUrl
    private val screenSaverIsActiveOrNotDS = dataStore.screenSaverIsActiveOrNot
    private val urlDownloadUpdateApkDS = dataStore.urlDownloadUpdateApk
    private val delayContentDS = dataStore.delayContentCms

    val serialNumber = dataStore.serialNumber.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ""
    )

    private val _settingState = MutableStateFlow(DataSettingState())
    val settingState get() = _settingState.asStateFlow()

    private val _errorMessageState = MutableStateFlow(ErrorMessageState())
    val errorMessageState = _errorMessageState.asStateFlow()

    private val validationEventChannel = Channel<AuthValidationEvent>()
    val validationEvents = validationEventChannel.receiveAsFlow()

    fun onAction(event: SettingFormEvent) {
        when (event) {
            SettingFormEvent.OnClickBtnRegister -> {
                onSubmitRegister()
            }

            SettingFormEvent.MigrateBackupData -> {
                viewModelScope.launch {
                    restoreDataFromDSv1()
                }
            }

            is SettingFormEvent.OnClickSwitchBtn -> {
                _settingState.update { it.copy(screenSaverIsActiveOrNot = event.isChecked) }
                viewModelScope.launch {
                    validationEventChannel.send(AuthValidationEvent.SwitchScreenSaverOnClick(event.isChecked))
                }
            }

            is SettingFormEvent.OnSaveDelayContent -> {
                viewModelScope.launch {
                    launch {
                        dataStore.setDelayContentCms(settingState.value.delayContent)
                    }

                    launch {
                        dataStore.setScreenSaverIsActiveOrNot(settingState.value.screenSaverIsActiveOrNot)
                    }

                    launch {
                        validationEventChannel.send(AuthValidationEvent.SaveDelayContentSuccess)
                    }
                }
            }

            is SettingFormEvent.OnSaveRegisterAndLoginData -> {
                onSaveRegisterAndLoginData()
            }

            is SettingFormEvent.OnUpdateUrlUpdateApk -> {
                viewModelScope.launch {
                    dataStore.setUrlDownloadUpdateApk(settingState.value.urlDownloadUpdateApk)
                    validationEventChannel.send(AuthValidationEvent.SaveUrlUpdateApkSuccess)
                }
            }

            is SettingFormEvent.OnSaveUrlSignage -> {
                saveUrlSignage()
            }

            is SettingFormEvent.OnDelayContentChange -> {
                _settingState.update { it.copy(delayContent = event.delayTime) }
            }

            is SettingFormEvent.OnDeviceNameChange -> {
                _settingState.update { it.copy(deviceName = event.deviceName) }
            }

            is SettingFormEvent.OnHostUrlChange -> {
                _settingState.update { it.copy(hostUrl = event.hostUrl) }
            }

            is SettingFormEvent.OnIdContentChange -> {
                _settingState.update { it.copy(idContent = event.idContent) }
            }

            is SettingFormEvent.OnIdDeviceChange -> {
                _settingState.update { it.copy(idDevice = event.idDevice) }
            }

            is SettingFormEvent.OnUrlWebSocketChange -> {
                _settingState.update { it.copy(hostWebSocketUrl = event.urlWebSocket) }
            }

            is SettingFormEvent.OnPasswordChange -> {
                _settingState.update {
                    it.copy(password = event.password)
                }
            }

            is SettingFormEvent.OnSerialNumberChange -> {
                _settingState.update { it.copy(serialNumber = event.serialNumber) }
            }

            is SettingFormEvent.OnUsernameChange -> {
                _settingState.update { it.copy(username = event.username) }
            }

            is SettingFormEvent.OnUpdateUrlUpdateApkNameChange -> {
                _settingState.update { it.copy(urlDownloadUpdateApk = event.url) }
            }
        }
    }

    private suspend fun restoreDataFromDSv1() {
        val fileConfig = File(FileUtils.configFileFromDSv1)
        val fileCredentials = File(FileUtils.credentialsFileFromDSv1)
        val fileDeviceAnalytic = File(FileUtils.deviceAnalyticFileFromDSv1)

        if (fileConfig.exists()) {
            val json = Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
                isLenient = true
            }
            val toJsonConfigDto = json.decodeFromString<ConfigDto>(fileConfig.readText())
            Log.d(TAG, "configDto: $toJsonConfigDto")
            toJsonConfigDto.baseUrl?.let {
                dataStore.setUrlHostSignage(it)
            } ?: Log.e(TAG, "baseUrl is null")
            toJsonConfigDto.websocketUrl?.let {
                dataStore.setWebSocketUrl(it)
            } ?: Log.e(TAG, "websocketUrl is null")
            toJsonConfigDto.temporaryContentTemplateId?.let {
                dataStore.setTemplateId(it.toString())
            } ?: Log.e(TAG, "temporaryContentTemplateId is null")
        }

        if (fileCredentials.exists()) {
            val json = Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
                isLenient = true
            }
            val jsonCredentials = json.decodeFromString<CredentialsDto>(fileCredentials.readText())
            Log.d(TAG, "credentialsDto: $jsonCredentials")
            jsonCredentials.user?.email?.let {
                dataStore.setUsername(it)
            } ?: Log.e(TAG, "email is null")
            jsonCredentials.token?.let {
                dataStore.setToken(it)
            } ?: Log.e(TAG, "token is null")
        }

        if (fileDeviceAnalytic.exists()) {
            val json = Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
                isLenient = true
            }
            val jsonDeviceAnalytic = json.decodeFromString<DeviceAnalyticsDto>(fileDeviceAnalytic.readText())
            Log.d(TAG, "deviceAnalyticDto: $jsonDeviceAnalytic")
            jsonDeviceAnalytic.deviceCode?.let {
                dataStore.setDeviceBoardId(it)
            } ?: Log.e(TAG, "deviceCode is null")
            jsonDeviceAnalytic.deviceName?.let {
                dataStore.setDeviceName(it)
            } ?: Log.e(TAG, "deviceName is null")
            jsonDeviceAnalytic.snDevice?.let {
                dataStore.setSerialNumber(it)
            } ?: Log.e(TAG, "snDevice is null")
            jsonDeviceAnalytic.serialNumber?.let {
                dataStore.setSerialNumberFromServer(it)
            } ?: Log.e(TAG, "serialNumber is null")
            jsonDeviceAnalytic.id?.let {
                dataStore.setIdDevice(it.toString())
            } ?: Log.e(TAG, "id is null")
            jsonDeviceAnalytic.templateId?.let {
                dataStore.setTemplateId(it.toString())
            } ?: Log.e(TAG, "templateId is null")
        }

        validationEventChannel.send(AuthValidationEvent.MigrateBackupDataSuccess("Data Migrated Successfully!"))
    }

    private fun onSaveRegisterAndLoginData() {
        val usernameResult = useCase.validateUsernameExecute(settingState.value.username)
        val passwordResult = useCase.validatePasswordExecute(settingState.value.password)
        val deviceNameAndSerialNumberResult = useCase.validateRegistrationExecute(
            FormRegisterDevice(
                deviceName = settingState.value.deviceName,
                serialNumber = settingState.value.serialNumber,
                macAddress = settingState.value.macAddress,
                wifiLevelDevice = settingState.value.wifiLevelDevice,
                latitude = settingState.value.latitude,
                longitude = settingState.value.longitude,
                totalSpaceDevice = settingState.value.totalSpaceDevice,
                freeSpaceDevice = settingState.value.freeSpaceDevice,
                uptime = settingState.value.uptime
            )
        )

        val hasError = listOf(
            deviceNameAndSerialNumberResult,
            usernameResult,
            passwordResult
        ).any { !it.successfull }

        _settingState.update {
            it.copy(
                deviceNameError = deviceNameAndSerialNumberResult.errorMessage,
                serialNumberError = deviceNameAndSerialNumberResult.errorMessage,
                usernameError = usernameResult.errorMessage,
                passwordError = passwordResult.errorMessage
            )
        }

        if (hasError) {
            return
        }

        viewModelScope.launch {
            launch {
                dataStore.setDeviceName(settingState.value.deviceName)
            }
            launch {
                dataStore.setUsername(settingState.value.username)
            }
            launch {
                dataStore.setSerialNumber(settingState.value.serialNumber)
            }
            launch {
                validationEventChannel.send(AuthValidationEvent.SaveLoginRegisterSuccess)
            }
        }
    }

    private fun onSubmitRegister() {
        val emailResult = useCase.validateUsernameExecute(settingState.value.username)
        val passwordResult = useCase.validatePasswordExecute(settingState.value.password)
        val hostUrlResult = useCase.validateHostUrlExecute(settingState.value.hostUrl)
        val registrationResult = useCase.validateRegistrationExecute(
            FormRegisterDevice(
                deviceName = settingState.value.deviceName,
                serialNumber = settingState.value.serialNumber,
                macAddress = settingState.value.macAddress,
                wifiLevelDevice = settingState.value.wifiLevelDevice,
                latitude = settingState.value.latitude,
                longitude = settingState.value.longitude,
                totalSpaceDevice = settingState.value.totalSpaceDevice,
                freeSpaceDevice = settingState.value.freeSpaceDevice,
                uptime = settingState.value.uptime
            )
        )

        val hasError = listOf(
            emailResult,
            passwordResult,
            registrationResult,
            hostUrlResult
        ).any { !it.successfull }

        _settingState.update {
            it.copy(
                usernameError = emailResult.errorMessage,
                passwordError = passwordResult.errorMessage
            )
        }

        _settingState.update {
            it.copy(
                deviceNameError = registrationResult.errorMessage,
                serialNumberError = registrationResult.errorMessage,
            )
        }

        _errorMessageState.update {
            it.copy(
                hostUrlErrorMessage = hostUrlResult.errorMessage
            )
        }

        if (hasError) {
            return
        }

        viewModelScope.launch {
            loginUser(
                hostUrl = settingState.value.hostUrl,
                username = settingState.value.username,
                password = settingState.value.password
            )
        }
    }

    private fun saveUrlSignage() {
        val hostUrlResult = useCase.validateHostUrlExecute(settingState.value.hostUrl)
        val webSocketCheckResult = useCase.validateWebSocketUrlExecute(settingState.value.hostWebSocketUrl)

        val hasError = listOf(
            hostUrlResult,
            webSocketCheckResult,
        ).any { !it.successfull }

        _errorMessageState.update {
            it.copy(
                hostUrlErrorMessage = hostUrlResult.errorMessage,
                urlWebSocketErrorMessage = webSocketCheckResult.errorMessage,
            )
        }

        if (hasError) {
            return
        }

        viewModelScope.launch {
            launch {
                dataStore.setUrlHostSignage(settingState.value.hostUrl)
            }
            launch {
                dataStore.setWebSocketUrl(settingState.value.hostWebSocketUrl)
            }
            launch {
                validationEventChannel.send(AuthValidationEvent.SaveUrlInputSuccess)
            }
        }
    }

    private suspend fun loginUser(hostUrl: String, username: String, password: String) {
        useCase.loginUser(hostUrl, username, password).collectLatest { result ->
            result
                .onLoading {
                    _settingState.update { it.copy(isLoading = true) }
                }
                .onSuccess {
                    Log.d("AuthViewModel", "loginDsPlayer => $it")
                    dataStore.setToken(it?.token.toString())
                    registerDsPlayer(hostUrl, it?.token.toString())
                    it?.let {
                        FileUtils.saveConfigCredentialsToInternalStorage(it)
                    }
                }.onFailure { _, msg, _ ->
                    _settingState.update { it.copy(isLoading = false) }
                    Log.e("AuthViewModel", "ErrorLoginDsPlayer => $msg")
                    validationEventChannel.send(
                        AuthValidationEvent.LoginFailed(msg.toString())
                    )
                }
        }
    }

    private suspend fun registerDsPlayer(hostUrl: String, token: String) {
        val ipAddress = getIpAddress(context)
        val macAddress = getMacAddress()
        val wifiLevelDevice = getWifiSignalLevel(context)
        val totalSpaceDevice = formatSize(getTotalInternalStorageSize())
        val freeSpaceDevice = formatSize(getFreeInternalStorageSize())
        val uptime = getDeviceUptime()
        val deviceBoardId = getDeviceBoardId(context)

        val registerPayload = RegisterPayload(
            deviceCode = deviceBoardId,
            deviceName = settingState.value.deviceName,
            macAddress = macAddress.toString(),
            wifiLevel = wifiLevelDevice.toString(),
            snDevice = settingState.value.serialNumber,
            latitude = "192",
            longitude = "192",
            totalSpace = totalSpaceDevice,
            freeSpace = freeSpaceDevice,
            uptime = uptime
        )

        useCase.registerDsPlayer(hostUrl, registerPayload, token).collectLatest { result ->
            result
                .onSuccess { dataRegisterDevice ->
                    dataStore.setIdDevice(dataRegisterDevice?.id.toString())
                    dataStore.setSerialNumberFromServer(dataRegisterDevice?.serialNumber.toString())
                    dataStore.setDeviceBoardId(dataRegisterDevice?.deviceCode.toString())
                    _settingState.update { it.copy(isLoading = false) }

                    Log.d(TAG, "registerDsPlayer => $dataRegisterDevice")
                    dataRegisterDevice?.let {
                        FileUtils.saveConfigDeviceRegisterToInternalStorage(it)
                    }
                    dataRegisterDevice?.let {
                        useCase.saveConfigRegisterToLocal(it)
                    }
                    validationEventChannel.send(
                        AuthValidationEvent.RegisterSuccess(dataRegisterDevice?.message.toString())
                    )
                }
                .onFailure { _, msg, _ ->
                    _settingState.update { it.copy(isLoading = false) }
                    Log.e(TAG, "ErrorRegisterDsPlayer => $msg")
                    validationEventChannel.send(
                        AuthValidationEvent.RegisterFailed(msg.toString())
                    )
                }
        }
    }

    private fun getIpAddress(context: Context): String {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val alternativeIpAddress = connectivityManager
            .getLinkProperties(connectivityManager.activeNetwork)
            ?.linkAddresses
            ?.get(0)
            ?.address
            ?.hostAddress

        val ip4Address = connectivityManager.getLinkProperties(connectivityManager.activeNetwork)
            ?.linkAddresses
            ?.map(LinkAddress::getAddress)
            ?.firstOrNull { it is Inet4Address }
            ?.hostAddress

        Log.i("TAG", "getIPAddress: $alternativeIpAddress")
        Log.i("TAG", "getIP4Address: $ip4Address")

        return ip4Address.toString()
    }

    private fun getWifiSignalLevel(context: Context): Int {
        // Mendapatkan instance dari WifiManager
        val wifiManager = context.getSystemService(WIFI_SERVICE) as WifiManager
        val wifiInfo = wifiManager.connectionInfo

        // Mendapatkan level sinyal WiFi (dBm)
        val level = WifiManager.calculateSignalLevel(wifiInfo.rssi, 5)
        val rssi = wifiInfo.rssi

        return level
    }

    @SuppressLint("HardwareIds")
    private fun getDeviceBoardId(context: Context): String {
        val id = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        return id
    }

    private fun getMacAddress(): String? {
        try {
            val process = Runtime.getRuntime().exec("cat /sys/class/net/wlan0/address")
            process.inputStream.bufferedReader().use {
                return it.readLine()?.trim()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }


    private fun getTotalInternalStorageSize(): Long {
        val internalStorageDir = Environment.getDataDirectory() // Mendapatkan direktori data internal
        val statFs = StatFs(internalStorageDir.path)
        val totalBytes: Long = statFs.totalBytes
        return totalBytes
    }

    private fun getFreeInternalStorageSize(): Long {
        val internalStorageDir = Environment.getDataDirectory() // Mendapatkan direktori data internal
        val statFs = StatFs(internalStorageDir.path)
        val freeBytes: Long = statFs.availableBytes
        return freeBytes
    }

    private fun formatSize(size: Long): String {
        val kiloByte = 1024
        val megaByte = kiloByte * 1024

        return when {
            size >= megaByte -> "${(size.toDouble() / megaByte).roundToLong()}"
            size >= kiloByte -> "${(size.toDouble() / kiloByte).roundToLong()}"
            else -> "$size"
        }
    }

    private fun getDeviceUptime(): String {
        val uptimeMillis = SystemClock.elapsedRealtime() // Mendapatkan uptime dalam milidetik
        val minutes = (uptimeMillis / (1000 * 60))
        return minutes.toString()
    }

    init {
        combine(
            usernameDS.distinctUntilChanged(),
            urlHostSignageDS.distinctUntilChanged(),
            dataStore.serialNumber.distinctUntilChanged()
        ) { username, hostUrl, snDevice ->
            _settingState.update {
                it.copy(username = username, hostUrl = hostUrl, serialNumber = snDevice)
            }
        }.launchIn(viewModelScope)

        deviceNameDS
            .distinctUntilChanged()
            .onEach { data ->
                _settingState.update {
                    it.copy(deviceName = data)
                }
            }.launchIn(viewModelScope)

        webSocketUrlDS
            .distinctUntilChanged()
            .onEach { data ->
                _settingState.update {
                    it.copy(hostWebSocketUrl = data)
                }
            }.launchIn(viewModelScope)

        idDeviceDS
            .distinctUntilChanged()
            .onEach { data ->
                _settingState.update {
                    it.copy(idDevice = data)
                }
            }.launchIn(viewModelScope)

        idContentDS
            .distinctUntilChanged()
            .onEach { templateId ->
                _settingState.update {
                    it.copy(idContent = templateId)
                }
            }.launchIn(viewModelScope)

        screenSaverIsActiveOrNotDS
            .distinctUntilChanged()
            .onEach { data ->
                _settingState.update {
                    it.copy(screenSaverIsActiveOrNot = data)
                }
            }.launchIn(viewModelScope)

        urlDownloadUpdateApkDS
            .distinctUntilChanged()
            .onEach { data ->
                _settingState.update {
                    it.copy(urlDownloadUpdateApk = data)
                }
            }.launchIn(viewModelScope)

        delayContentDS
            .distinctUntilChanged()
            .onEach { data ->
                _settingState.update {
                    it.copy(delayContent = data)
                }
            }.launchIn(viewModelScope)
    }

    companion object {
        private const val TAG = "AuthViewModel"
    }
}
