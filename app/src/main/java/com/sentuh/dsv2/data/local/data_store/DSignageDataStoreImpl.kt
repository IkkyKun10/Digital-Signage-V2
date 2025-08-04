package com.sentuh.dsv2.data.local.data_store

import android.content.Context
import android.provider.Settings.Global.DEVICE_NAME
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sentuh.dsv2.domain.local_persistent.DSignageDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * @author riezky maisyar
 */


private const val PREF_NAME = "preferensi_data_store"

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = PREF_NAME)

class DSignageDataStoreImpl(
    private val context: Context
) : DSignageDataStore {

    private val deviceNameKey = stringPreferencesKey(DEVICE_NAME)
    private val serialNumberKey = stringPreferencesKey(SERIAL_NUMBER)
    private val deviceIdKey = stringPreferencesKey(DEVICE_ID)
    private val webSocketUrlKey = stringPreferencesKey(WEB_SOCKET_URL)
    private val descriptionRunningTextKey = stringPreferencesKey(DESCRIPTION_RUNNING_TEXT)
    private val usernameKey = stringPreferencesKey(USERNAME)
    private val tokenKey = stringPreferencesKey(TOKEN)
    private val screenSaverIsActiveOrNotKey = booleanPreferencesKey(SCREEN_SAVER_IS_ACTIVE_OR_NOT)
    private val delayContentCmsKey = stringPreferencesKey(DELAY_CONTENT_CMS)
    private val urlHostSignageKey = stringPreferencesKey(URL_HOST_SIGNAGE)
    private val idContentKey = stringPreferencesKey(ID_CONTENT)
    private val idDeviceKey = stringPreferencesKey(ID_DEVICE)
    private val urlDownloadUpdateApkKey = stringPreferencesKey(URL_DOWNLOAD_UPDATE_APK)
    private val serialNumberFromServerKey = stringPreferencesKey(SERIAL_NUMBER_FROM_SERVER)
    private val isMigrateFinishedKey = booleanPreferencesKey(IS_MIGRATE_FINISHED)
    private val campaignIdKey = intPreferencesKey(CAMPAIGN_ID)
    private val isCampaignKey = booleanPreferencesKey(IS_CAMPAIGN)


    override val deviceName: Flow<String>
        get() = context.dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    Log.e("DataStore deviceName", exception.message.toString())
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { value ->
                value[deviceNameKey] ?: ""
            }

    override val serialNumber: Flow<String>
        get() = context.dataStore.data
            .catch { e ->
                if (e is IOException) {
                    Log.e("DataStore serialNumber", e.message.toString())
                    emit(emptyPreferences())
                } else {
                    throw e
                }
            }
            .map { value ->
                value[serialNumberKey] ?: ""
            }

    override val deviceBoardId: Flow<String>
        get() = context.dataStore.data
            .catch { e ->
                if (e is IOException) {
                    Log.e("DataStore deviceId", e.message.toString())
                    emit(emptyPreferences())
                } else {
                    throw e
                }
            }
            .map { value ->
                value[deviceIdKey] ?: ""
            }

    override val webSocketUrl: Flow<String>
        get() = context.dataStore.data
            .catch { e ->
                if (e is IOException) {
                    Log.e("DataStore WebSocketUrl", e.message.toString())
                    emit(emptyPreferences())
                } else {
                    throw e
                }
            }
            .map { value ->
                value[webSocketUrlKey] ?: ""
            }

    override val descriptionRunningText: Flow<String>
        get() = context.dataStore.data
            .catch { e ->
                if (e is IOException) {
                    Log.e("DataStore DescriptionRunningText", e.message.toString())
                    emit(emptyPreferences())
                } else {
                    throw e
                }
            }
            .map { value ->
                value[descriptionRunningTextKey] ?: ""
            }

    override val username: Flow<String>
        get() = context.dataStore.data
            .catch { e ->
                if (e is IOException) {
                    Log.e("DataStore Username", e.message.toString())
                    emit(emptyPreferences())
                } else {
                    throw e
                }
            }
            .map { value ->
                value[usernameKey] ?: ""
            }

    override val token: Flow<String>
        get() = context.dataStore.data
            .catch { e ->
                if (e is IOException) {
                    Log.e("DataStore Token", e.message.toString())
                    emit(emptyPreferences())
                } else {
                    throw e
                }
            }
            .map { value ->
                value[tokenKey] ?: ""
            }

    override val screenSaverIsActiveOrNot: Flow<Boolean>
        get() = context.dataStore.data
            .catch { e ->
                if (e is IOException) {
                    Log.e("DataStore ScreenSaverIsActiveOrNot", e.message.toString())
                    emit(emptyPreferences())
                } else {
                    throw e
                }
            }
            .map { value ->
                value[screenSaverIsActiveOrNotKey] ?: false
            }

    override val delayContentCms: Flow<String>
        get() = context.dataStore.data
            .catch { e ->
                if (e is IOException) {
                    Log.e("DataStore DelayContentCms", e.message.toString())
                    emit(emptyPreferences())
                } else {
                    throw e
                }
            }
            .map { value ->
                value[delayContentCmsKey] ?: "30"
            }

    override val urlHostSignage: Flow<String>
        get() = context.dataStore.data
            .catch { e ->
                if (e is IOException) {
                    Log.e("DataStore UrlHostSignage", e.message.toString())
                    emit(emptyPreferences())
                } else {
                    throw e
                }
            }
            .map { value ->
                value[urlHostSignageKey] ?: ""
            }

    override val templateId: Flow<String>
        get() = context.dataStore.data
            .catch { e ->
                if (e is IOException) {
                    Log.e("DataStore IdContent", e.message.toString())
                    emit(emptyPreferences())
                } else {
                    throw e
                }
            }
            .map { value ->
                value[idContentKey] ?: ""
            }

    override val idDevice: Flow<String>
        get() = context.dataStore.data
            .catch { e ->
                if (e is IOException) {
                    Log.e("DataStore IdDevice", e.message.toString())
                    emit(emptyPreferences())
                } else {
                    throw e
                }
            }
            .map { value ->
                value[idDeviceKey] ?: ""
            }

    override val urlDownloadUpdateApk: Flow<String>
        get() = context.dataStore.data
            .catch { e ->
                if (e is IOException) {
                    Log.e("DataStore UrlDownloadUpdateApk", e.message.toString())
                    emit(emptyPreferences())
                } else {
                    throw e
                }
            }
            .map { value ->
                value[urlDownloadUpdateApkKey] ?: ""
            }

    override val serialNumberFromServer: Flow<String>
        get() = context.dataStore.data
            .catch { e ->
                if (e is IOException) {
                    Log.e("DataStore SerialNumberFromServer", e.message.toString())
                    emit(emptyPreferences())
                } else {
                    throw e
                }
            }
            .map { value ->
                value[serialNumberFromServerKey] ?: ""
            }

    override val isMigrateFinished: Flow<Boolean>
        get() = context.dataStore.data
            .catch { e ->
                if (e is IOException) {
                    Log.e("DataStore IsMigrateFinished", e.message.toString())
                    emit(emptyPreferences())
                } else {
                    throw e
                }
            }
            .map { value ->
                value[isMigrateFinishedKey] == true
            }

    override val campaignId: Flow<Int>
        get() = context.dataStore.data
            .catch { e ->
                if (e is IOException) {
                    Log.e("DataStore CampaignId", e.message.toString())
                    emit(emptyPreferences())
                } else {
                    throw e
                }
            }
            .map { value ->
                value[campaignIdKey] ?: 0
            }

    override val isCampaign: Flow<Boolean>
        get() = context.dataStore.data
            .catch { e ->
                if (e is IOException) {
                    Log.e("DataStore IsCampaign", e.message.toString())
                    emit(emptyPreferences())
                } else {
                    throw e
                }
            }
            .map { value ->
                value[isCampaignKey] ?: false
            }

    override suspend fun setIsCampaign(isCampaign: Boolean) {
        context.dataStore.edit { pref ->
            pref[isCampaignKey] = isCampaign
        }
    }

    override suspend fun setCampaignId(campaignId: Int) {
        context.dataStore.edit { pref ->
            pref[campaignIdKey] = campaignId
        }
    }

    override suspend fun setIsMigrateFinished(isMigrateFinished: Boolean) {
        context.dataStore.edit { pref ->
            pref[isMigrateFinishedKey] = isMigrateFinished
        }
    }

    override suspend fun setScreenSaverIsActiveOrNot(enable: Boolean) {
        context.dataStore.edit { pref ->
            pref[screenSaverIsActiveOrNotKey] = enable
        }
    }

    override suspend fun setDelayContentCms(delay: String) {
        context.dataStore.edit { pref ->
            pref[delayContentCmsKey] = delay
        }
    }

    override suspend fun setUrlHostSignage(url: String) {
        context.dataStore.edit { pref ->
            pref[urlHostSignageKey] = url
        }
    }

    override suspend fun setTemplateId(id: String) {
        context.dataStore.edit { pref ->
            pref[idContentKey] = id
        }
    }

    override suspend fun setIdDevice(id: String) {
        context.dataStore.edit { pref ->
            pref[idDeviceKey] = id
        }
    }

    override suspend fun setUrlDownloadUpdateApk(url: String) {
        context.dataStore.edit { pref ->
            pref[urlDownloadUpdateApkKey] = url
        }
    }

    override suspend fun setDeviceName(deviceName: String) {
        context.dataStore.edit { pref ->
            pref[deviceNameKey] = deviceName
        }
    }

    override suspend fun setSerialNumber(serialNumber: String) {
        context.dataStore.edit { pref ->
            pref[serialNumberKey] = serialNumber
        }
    }

    override suspend fun setDeviceBoardId(deviceId: String) {
        context.dataStore.edit { pref ->
            pref[deviceIdKey] = deviceId
        }
    }

    override suspend fun setWebSocketUrl(webSocketUrl: String) {
        context.dataStore.edit { pref ->
            pref[webSocketUrlKey] = webSocketUrl
        }
    }

    override suspend fun setDescriptionRunningText(descriptionRunningText: String) {
        context.dataStore.edit { pref ->
            pref[descriptionRunningTextKey] = descriptionRunningText
        }
    }

    override suspend fun setUsername(username: String) {
        context.dataStore.edit { pref ->
            pref[usernameKey] = username
        }
    }

    override suspend fun setToken(token: String) {
        context.dataStore.edit { pref ->
            pref[tokenKey] = token
        }
    }

    override suspend fun setSerialNumberFromServer(serialNumber: String) {
        context.dataStore.edit { pref ->
            pref[serialNumberFromServerKey] = serialNumber
        }
    }

    companion object {
        const val DEVICE_NAME = "device_name"
        const val SERIAL_NUMBER = "serial_number"
        const val DEVICE_ID = "device_id"
        const val WEB_SOCKET_URL = "web_socket_url"
        const val DESCRIPTION_RUNNING_TEXT = "description_running_text"
        const val USERNAME = "username"
        const val TOKEN = "token"
        const val SCREEN_SAVER_IS_ACTIVE_OR_NOT = "screen_saver_is_active_or_not"
        const val DELAY_CONTENT_CMS = "delay_content_cms"
        const val URL_HOST_SIGNAGE = "url_host_signage"
        const val ID_CONTENT = "id_content"
        const val ID_DEVICE = "id_device"
        const val URL_DOWNLOAD_UPDATE_APK = "url_download_update_apk"
        const val SERIAL_NUMBER_FROM_SERVER = "serial_number_from_server"
        const val IS_MIGRATE_FINISHED = "is_migrate_finished"
        const val CAMPAIGN_ID = "campaign_id"
        const val IS_CAMPAIGN = "is_campaign"

    }
}