package com.sentuh.dsv2.domain.local_persistent

import kotlinx.coroutines.flow.Flow

/**
 * @author riezky maisyar
 */

interface DSignageDataStore {
    val deviceName: Flow<String>
    val serialNumber: Flow<String>
    val deviceId: Flow<String>
    val webSocketUrl: Flow<String>
    val descriptionRunningText: Flow<String>
    val username: Flow<String>
    val token: Flow<String>
    val screenSaverIsActiveOrNot: Flow<Boolean>
    val delayContentCms: Flow<String>
    val urlHostSignage: Flow<String>
    val idContent: Flow<String>
    val idDevice: Flow<String>
    val urlDownloadUpdateApk : Flow<String>
    val serialNumberFromServer: Flow<String>

    suspend fun setDeviceName(deviceName: String)
    suspend fun setSerialNumber(serialNumber: String)
    suspend fun setDeviceId(deviceId: String)
    suspend fun setWebSocketUrl(webSocketUrl: String)
    suspend fun setDescriptionRunningText(descriptionRunningText: String)
    suspend fun setUsername(username: String)
    suspend fun setToken(token: String)
    suspend fun setScreenSaverIsActiveOrNot(enable: Boolean)
    suspend fun setDelayContentCms(delay: String)
    suspend fun setUrlHostSignage(url: String)
    suspend fun setIdContent(id: String)
    suspend fun setIdDevice(id: String)
    suspend fun setUrlDownloadUpdateApk(url: String)
    suspend fun setSerialNumberFromServer(serialNumber: String)

}