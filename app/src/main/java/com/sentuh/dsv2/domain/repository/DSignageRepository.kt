package com.sentuh.dsv2.domain.repository

import android.content.Context
import com.sentuh.dsv2.data.remote.model.ErrorResponse
import com.sentuh.dsv2.data.remote.model.WebSocketDto
import com.sentuh.dsv2.data.remote.payload.MediaAnalyticItem
import com.sentuh.dsv2.data.remote.payload.MediaParamsPayload
import com.sentuh.dsv2.data.remote.payload.RegisterPayload
import com.sentuh.dsv2.data.utils.Resource
import com.sentuh.dsv2.domain.model.CampaignScheduleDomain
import com.sentuh.dsv2.domain.model.CampaignResultDomain
import com.sentuh.dsv2.domain.model.DownloadContentDomain
import com.sentuh.dsv2.domain.model.LoginDomain
import com.sentuh.dsv2.domain.model.MediaAnalyticItemDomain
import com.sentuh.dsv2.domain.model.MessageDomain
import com.sentuh.dsv2.domain.model.RegisterDomain
import com.sentuh.dsv2.domain.model.SubscribeToChannelModel
import com.sentuh.dsv2.domain.model.TemplateInfoDomain
import com.sentuh.dsv2.domain.model.TemplateResultDomain
import com.sentuh.dsv2.domain.model.TemplateVersionDomain
import com.sentuh.dsv2.domain.model.CommandWebsocketData
import com.sentuh.dsv2.domain.model.FaceDetection
import com.sentuh.dsv2.domain.model.RssFeed
import com.sentuh.dsv2.domain.model.TimeServerDomain
import kotlinx.coroutines.flow.Flow
import java.io.File

/**
 * @author riezky maisyar
 */

interface DSignageRepository {
    fun login(hostUrl: String, username: String, password: String):
            Flow<Resource<LoginDomain, ErrorResponse>>

    fun registerDevice(hostUrl: String, registerPayload: RegisterPayload, token: String) :
            Flow<Resource<RegisterDomain, ErrorResponse>>

    fun connectForContentDSignageWebSockets(
        wsUrl: String,
        subscribe: SubscribeToChannelModel
    ) : Flow<WebSocketDto>

    suspend fun initWebSocket(wsUrl: String)

    fun getPusherFromServer(idDevice: String) : Flow<String>

    suspend fun subscribeToChannel(data: SubscribeToChannelModel)

    suspend fun insertCommandWebSocketToLocal(data: CommandWebsocketData, idDevice: Int)

    fun getDownloadContentMedia(
        hostUrl: String,
        idContent: String,
        idDevice: String,
        fromChangeTemplate: Boolean,
        isCampaign: Boolean
    ) : Flow<Resource<DownloadContentDomain, ErrorResponse>>

    fun getDownloadContentMediaFromLocal(idDevice: String) : Flow<DownloadContentDomain?>

    suspend fun insertDownloadContentMediaToLocal(
        downloadContentDomain: DownloadContentDomain,
        idDevice: String
    )

    fun getWebSocketDataFromLocal(idDevice: String) : Flow<CommandWebsocketData?>

    suspend fun saveConfigRegisterToLocal(registerDomain: RegisterDomain)

    suspend fun downloadFileContent(
        urlDownload: String,
        nameFile: String,
        context: Context,
        isCampaign: Boolean,
        onFinish: (filePath: String) -> Unit
    )

    suspend fun closeWebSocket()

    fun downloadAndInstallUpdateDevice(url: String) : Flow<Float>

    fun getTemplateInfo(
        hostUrl: String,
        templateId: Int,
    ) : Flow<Resource<TemplateInfoDomain, ErrorResponse>>

    fun getTemplateVersion(
        hostUrl: String,
        deviceId: Int,
    ) : Flow<Resource<TemplateVersionDomain, ErrorResponse>>

    fun sendMediaAnalytics(
        hostUrl: String,
        payload: MediaParamsPayload,
        token: String
    ) : Flow<Resource<MessageDomain, ErrorResponse>>

    fun getCampaignSchedule(
        hostUrl: String,
        deviceId: String,
        token: String
    ) : Flow<Resource<CampaignResultDomain, ErrorResponse>>

    fun getSearchTemplate(
        hostUrl: String,
        query: String,
        token: String
    ) : Flow<Resource<TemplateResultDomain, ErrorResponse>>

    fun uploadCaptureScreen(
        hostUrl: String,
        file: File,
        token: String,
        deviceId: String
    ) : Flow<Resource<MessageDomain, ErrorResponse>>

    fun getMediaAnalyticsFromEntity() : Flow<List<MediaAnalyticItem>?>

    suspend fun insertMediaAnalytics(mediaAnalytic: MediaAnalyticItemDomain) : Boolean

    suspend fun deleteAllMediaAnalytics() : Boolean

    fun getMediaAnalyticsByFilename(filename: String): Flow<MediaAnalyticItemDomain?>

    fun getCampaignScheduleListFromEntity(): Flow<List<CampaignScheduleDomain>>

    suspend fun deleteAllCampaignSchedule() : Boolean

    fun getTimeServer(hostUrl: String, deviceId: String) : Flow<Resource<TimeServerDomain, ErrorResponse>>

    suspend fun insertCampaignContentToEntity(
        campaignContentDomain: DownloadContentDomain,
        deviceId: String,
        campaignId: String
    ) : Boolean

    fun getCampaignContentFromDB(campaignId: String) : Flow<DownloadContentDomain?>

    suspend fun deleteAllCampaignContentAtDB() : Boolean
    suspend fun deleteCampaignContentAtDB(campaignId: String) : Boolean

    suspend fun saveCurrentContentToInternalStorage(
        dataContent: FaceDetection,
        file: File,
    ) : Boolean

    suspend fun getRssTemplate(url: String) : RssFeed?
}