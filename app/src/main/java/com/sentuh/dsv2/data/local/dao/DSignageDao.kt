package com.sentuh.dsv2.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.sentuh.dsv2.data.local.entity.model.CampaignContentEntity
import com.sentuh.dsv2.data.local.entity.model.CampaignScheduleEntity
import com.sentuh.dsv2.data.local.entity.model.DownloadContentEntity
import com.sentuh.dsv2.data.local.entity.model.MediaAnalyticItemEntity
import com.sentuh.dsv2.data.local.entity.model.RegisterEntity
import com.sentuh.dsv2.data.local.entity.model.WebSocketEntity
import kotlinx.coroutines.flow.Flow

/**
 * @author riezky maisyar
 */

@Dao
interface DSignageDao {
    @Query("SELECT * FROM register_data_cms WHERE deviceCode = :deviceCodeId LIMIT 1")
    fun getDeviceRegister(deviceCodeId: String): Flow<RegisterEntity?>

    @Upsert
    suspend fun upsertRegister(registerEntity: RegisterEntity)

    @Upsert
    suspend fun upsertWebSocketEvent(event: WebSocketEntity)

    @Query("SELECT * FROM data_websocket WHERE idDevice = :idDevice LIMIT 1")
    fun getWebSocketEvent(idDevice: String): Flow<WebSocketEntity?>

    @Upsert
    suspend fun upsertDownloadContent(downloadContentEntity: DownloadContentEntity)

    @Query("SELECT * FROM download_content WHERE idDevice = :idDevice LIMIT 1")
    fun getDownloadContent(idDevice: String): Flow<DownloadContentEntity?>

    @Upsert
    suspend fun upsertMediaAnalytics(mediaAnalytic: MediaAnalyticItemEntity)

    @Query("SELECT * FROM media_analytics")
    fun getMediaAnalytics(): Flow<List<MediaAnalyticItemEntity>>

    @Query("DELETE FROM download_content")
    suspend fun deleteAllDownloadContent()

    @Query("DELETE FROM media_analytics")
    suspend fun deleteAllMediaAnalytics()

    @Query("SELECT * FROM media_analytics WHERE filename = :filename LIMIT 1")
    fun getMediaAnalyticsByFilename(filename: String): Flow<MediaAnalyticItemEntity?>

    @Upsert
    suspend fun upsertCampaignScheduleToEntity(campaignScheduleEntity: CampaignScheduleEntity)

    @Query("SELECT * FROM campaigns_result")
    fun getListCampaignSchedule() : Flow<List<CampaignScheduleEntity>>

    @Query("DELETE FROM campaigns_result")
    suspend fun deleteAllCampaignSchedule()

    @Upsert
    suspend fun upsertDownloadCampaignContent(content: CampaignContentEntity)

    @Query("SELECT * FROM campaign_content WHERE campaignId = :campaignId LIMIT 1")
    fun getCampaignContent(campaignId: String) : Flow<CampaignContentEntity?>

    @Query("DELETE FROM campaign_content")
    suspend fun deleteAllCampaignContentFromDB()

    @Query("DELETE FROM campaign_content WHERE campaignId = :campaignId")
    suspend fun deleteCampaignContentAtDB(campaignId: String)

}