package com.sentuh.dsv2.data.local.entity.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sentuh.dsv2.domain.model.DownloadContentDomain

@Entity(tableName = "download_content")
data class DownloadContentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int? = 0,
    val campaignId: String? = null,
    val contentTemplateId: Int? = null,
    val isCampaign: Boolean? = null,
    val listLayout: LayoutListEntity? = null,
    val message: String? = null,
    val status: Boolean? = null
) {
    fun toDomain() = DownloadContentDomain(
        id = id,
        campaignId = campaignId,
        contentTemplateId = contentTemplateId,
        isCampaign = isCampaign,
        listLayout = listLayout?.toDomain(),
        message = message,
        status = status
    )
}

data class LayoutListEntity(
    val layouts: List<LayoutEntity>? = null,
) {
    fun toDomain() = layouts?.map { it.toDomain() }
}
