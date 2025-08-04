package com.sentuh.dsv2.data.local.entity.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sentuh.dsv2.domain.model.DownloadContentDomain

/**
 * @author riezky maisyar
 */

@Entity(tableName = "campaign_content")
data class CampaignContentEntity(
    @PrimaryKey val campaignId: String = "",
    val deviceId: String = "",
    val contentTemplateId: Int? = null,
    val isCampaign: Boolean? = null,
    val listLayout: LayoutListEntity? = null,
    val message: String? = null,
    val status: Boolean? = null
) {
    fun toDomain() = DownloadContentDomain(
        deviceId = deviceId,
        campaignId = campaignId,
        contentTemplateId = contentTemplateId,
        isCampaign = isCampaign,
        listLayout = listLayout?.toDomain(),
        message = message,
        status = status
    )
}