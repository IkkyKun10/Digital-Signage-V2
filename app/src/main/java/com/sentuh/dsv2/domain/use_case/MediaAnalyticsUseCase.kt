package com.sentuh.dsv2.domain.use_case

import com.sentuh.dsv2.data.remote.payload.MediaParamsPayload
import com.sentuh.dsv2.domain.model.MediaAnalyticItemDomain
import com.sentuh.dsv2.domain.repository.DSignageRepository
import javax.inject.Inject

/**
 * @author riezky maisyar
 */

class MediaAnalyticsUseCase @Inject constructor(
    private val repository: DSignageRepository
) {
    fun getMediaAnalytics() = repository.getMediaAnalyticsFromEntity()

    suspend fun insertMediaAnalyticsToLocal(
        mediaAnalytics: MediaAnalyticItemDomain
    ) = repository.insertMediaAnalytics(mediaAnalytics)

    suspend fun deleteAllMediaAnalytics() =
        repository.deleteAllMediaAnalytics()

    fun sendMediaAnalyticsToServer(
        hostUrl: String,
        payload: MediaParamsPayload,
        token: String
    ) = repository.sendMediaAnalytics(
        hostUrl = hostUrl,
        payload = payload,
        token = token
    )

    fun getMediaAnalyticsByFilename(
        filename: String
    ) = repository.getMediaAnalyticsByFilename(filename)
}