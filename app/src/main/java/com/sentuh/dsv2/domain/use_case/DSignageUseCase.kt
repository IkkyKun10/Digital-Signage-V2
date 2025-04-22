package com.sentuh.dsv2.domain.use_case

import android.content.Context
import com.sentuh.dsv2.domain.model.DownloadContentDomain
import com.sentuh.dsv2.domain.model.SubscribeToChannelModel
import com.sentuh.dsv2.domain.model.WebSocketDomain
import com.sentuh.dsv2.domain.repository.DSignageRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * @author riezky maisyar
 */

class DSignageUseCase @Inject constructor(
    private val repository: DSignageRepository
) {
    fun connectForContentDSignageWebSockets() =
        repository.connectForContentDSignageWebSockets()

    fun getPusherFromServer(idDevice: String) = repository.getPusherFromServer(idDevice)

    suspend fun subsribeToChannel(data: SubscribeToChannelModel) =
        repository.subscribeToChannel(data)

    suspend fun initWebSocket(wsUrl: String) = repository.initWebSocket(wsUrl)

    suspend fun insertWebSocketEventToLocal(data: WebSocketDomain, idDevice: Int) =
        repository.insertWebSocketEvent(data, idDevice)

    fun getWebSocketEventFromLocal(idDevice: String) = repository.getWebSocketEvent(idDevice)

    fun getDownloadContentMedia(
        hostUrl: String,
        idContent: String,
        idDevice: String
    ) = repository.getDownloadContentMedia(
        hostUrl,
        idContent,
        idDevice
    )

    fun getDownloadContentMediaFromLocal(idDevice: String) : Flow<DownloadContentDomain?> =
        repository.getDownloadContentMediaFromLocal(idDevice)

    suspend fun insertDownloadContentMediaToLocal(
        downloadContentDomain: DownloadContentDomain,
        idDevice: String
    ) = repository.insertDownloadContentMediaToLocal(
        downloadContentDomain,
        idDevice
    )

    suspend fun downloadFileContent(
        urlDownload: String,
        nameFile: String,
        context: Context,
        onFinish: (filePath: String) -> Unit
    ) = repository.downloadFileContent(urlDownload, nameFile, context, onFinish)

    suspend fun closeWebSocket() = repository.closeWebSocket()

    fun downloadAndInstallUpdateDevice(url: String) : Flow<Float> = repository.downloadAndInstallUpdateDevice(url)
}