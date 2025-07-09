package com.sentuh.dsv2.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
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
}