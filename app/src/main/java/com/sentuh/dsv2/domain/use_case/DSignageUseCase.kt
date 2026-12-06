package com.sentuh.dsv2.domain.use_case

import android.content.Context
import com.sentuh.dsv2.domain.model.DownloadContentDomain
import com.sentuh.dsv2.domain.model.SubscribeToChannelModel
import com.sentuh.dsv2.domain.model.CommandWebsocketData
import com.sentuh.dsv2.domain.model.FaceDetection
import com.sentuh.dsv2.domain.repository.DSignageRepository
import kotlinx.coroutines.flow.Flow
import java.io.File
import javax.inject.Inject

/**
 * @author riezky maisyar
 */

class DSignageUseCase @Inject constructor(
    private val repository: DSignageRepository
) {
    fun connectForContentDSignageWebSockets(
        wsUrl: String,
        subscribe: SubscribeToChannelModel
    ) = repository.connectForContentDSignageWebSockets(wsUrl, subscribe)

    fun getPusherFromServer(idDevice: String) = repository.getPusherFromServer(idDevice)

    suspend fun subsribeToChannel(data: SubscribeToChannelModel) =
        repository.subscribeToChannel(data)

    suspend fun initWebSocket(wsUrl: String) = repository.initWebSocket(wsUrl)

    suspend fun insertCommandWebSocketToLocal(data: CommandWebsocketData, idDevice: Int) =
        repository.insertCommandWebSocketToLocal(data, idDevice)

    fun getDataWebSocketFromLocal(idDevice: String) = repository.getWebSocketDataFromLocal(idDevice)

    fun getDownloadContentMedia(
        hostUrl: String,
        idContent: String,
        idDevice: String,
        fromChangeTemplate: Boolean,
        isCampaign: Boolean
    ) = repository.getDownloadContentMedia(
        hostUrl,
        idContent,
        idDevice,
        fromChangeTemplate,
        isCampaign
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
        isCampaign: Boolean,
        onFinish: (filePath: String) -> Unit
    ) = repository.downloadFileContent(urlDownload, nameFile, context, isCampaign, onFinish)

    suspend fun closeWebSocket() = repository.closeWebSocket()

    fun downloadAndInstallUpdateDevice(url: String) : Flow<Float> = repository.downloadAndInstallUpdateDevice(url)

    fun getTemplateInfo(
        hostUrl: String,
        templateId: Int,
    ) = repository.getTemplateInfo(hostUrl, templateId)

    fun getSearchTemplate(
        hostUrl: String,
        searchQuery: String,
        token: String
    ) = repository.getSearchTemplate(hostUrl, searchQuery, token)

    fun getTimeServer(hostUrl: String, deviceId: String) =
        repository.getTimeServer(hostUrl, deviceId)

    suspend fun saveCurrentContentToInternalStorage(
        dataContent: FaceDetection,
        file: File,
    ) = repository.saveCurrentContentToInternalStorage(dataContent, file)

    suspend fun getRssTemplate(url: String) = repository.getRssTemplate(url)
}