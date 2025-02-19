package com.sentuh.dsv2.domain.model

import com.sentuh.dsv2.data.local.entity.model.DownloadContentEntity
import com.sentuh.dsv2.data.local.entity.model.LayoutListEntity
import kotlinx.serialization.Serializable

@Serializable
data class DownloadContentDomain(
    val id: String? = null,
    val campaignId: String? = null,
    val contentTemplateId: Int? = null,
    val isCampaign: Boolean? = null,
    val listLayout: List<LayoutDomain>? = null,
    val message: String? = null,
    val status: Boolean? = null
) {
    fun toEntity(idDevice: String) = DownloadContentEntity(
        idDevice = idDevice,
        campaignId = campaignId,
        contentTemplateId = contentTemplateId,
        isCampaign = isCampaign,
        listLayout = LayoutListEntity(layouts = listLayout?.map { it.toEntity() }),
        message = message,
        status = status,
    )
}
