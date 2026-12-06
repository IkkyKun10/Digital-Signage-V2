package com.sentuh.dsv2.domain.use_case

import com.sentuh.dsv2.domain.model.DownloadContentDomain
import com.sentuh.dsv2.domain.repository.DSignageRepository
import javax.inject.Inject

/**
 * @author riezky maisyar
 */

class CampaignUseCase @Inject constructor(
    private val repository: DSignageRepository
) {
    fun getListCampaignScheduleFromDB() = repository.getCampaignScheduleListFromEntity()
    fun getCampaignSchedule(
        hostUrl: String,
        deviceId: String,
        token: String
    ) = repository.getCampaignSchedule(
        hostUrl,
        deviceId,
        token
    )
    fun getCampaignContent(campaignId: String) = repository.getCampaignContentFromDB(campaignId)
    suspend fun insertCampaignContentToEntity(
        content: DownloadContentDomain,
        deviceId: String,
        campaignId: String
    ) = repository.insertCampaignContentToEntity(content, deviceId, campaignId)
    suspend fun deleteAllCampaignContent() = repository.deleteAllCampaignContentAtDB()
    suspend fun deleteAllCampaignSchedule() = repository.deleteAllCampaignSchedule()
    suspend fun deleteCampaignContentAtDB(campaignId: String) = repository.deleteCampaignContentAtDB(campaignId)
}