package com.sentuh.dsv2.domain.repository

import android.content.Context
import com.sentuh.dsv2.data.remote.model.ErrorResponse
import com.sentuh.dsv2.data.remote.model.WebSocketDto
import com.sentuh.dsv2.data.remote.payload.RegisterPayload
import com.sentuh.dsv2.data.utils.Resource
import com.sentuh.dsv2.domain.model.DownloadContentDomain
import com.sentuh.dsv2.domain.model.LoginDomain
import com.sentuh.dsv2.domain.model.RegisterDomain
import com.sentuh.dsv2.domain.model.SubscribeToChannelModel
import com.sentuh.dsv2.domain.model.WebSocketDomain
import kotlinx.coroutines.flow.Flow

/**
 * @author riezky maisyar
 */

interface DSignageRepository {
    fun login(hostUrl: String, username: String, password: String):
            Flow<Resource<LoginDomain, ErrorResponse>>

    fun registerDevice(hostUrl: String, registerPayload: RegisterPayload, token: String) :
            Flow<Resource<RegisterDomain, ErrorResponse>>

    fun connectForContentDSignageWebSockets() : Flow<WebSocketDto>

    suspend fun initWebSocket(wsUrl: String)

    fun getPusherFromServer(idDevice: String) : Flow<String>

    suspend fun subscribeToChannel(data: SubscribeToChannelModel)

    suspend fun insertWebSocketEvent(data: WebSocketDomain, idDevice: Int)

    fun getDownloadContentMedia(
        hostUrl: String,
        idContent: String,
        idDevice: String
    ) : Flow<Resource<DownloadContentDomain, ErrorResponse>>

    fun getDownloadContentMediaFromLocal(idDevice: String) : Flow<DownloadContentDomain?>

    suspend fun insertDownloadContentMediaToLocal(
        downloadContentDomain: DownloadContentDomain,
        idDevice: String
    )

    fun getWebSocketEvent(idDevice: String) : Flow<WebSocketDomain?>

    suspend fun saveConfigRegisterToLocal(registerDomain: RegisterDomain)

    suspend fun downloadFileContent(
        urlDownload: String,
        nameFile: String,
        context: Context,
        onFinish: (filePath: String) -> Unit
    )

    suspend fun closeWebSocket()

    fun downloadAndInstallUpdateDevice(url: String) : Flow<Float>
}