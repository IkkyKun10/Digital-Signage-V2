package com.sentuh.dsv2.data.local.entity.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sentuh.dsv2.domain.model.CampaignScheduleDomain

/**
 * @author riezky maisyar
 */

@Entity(tableName = "campaigns_result")
data class CampaignScheduleEntity(
    @ColumnInfo(name = "campaign_name")
    val campaignName: String? = null,
    @ColumnInfo(name = "date_start")
    val dateStart: String? = null,
    @ColumnInfo(name = "content_template_id")
    val contentTemplateId: Int? = null,
    @ColumnInfo(name = "time_start")
    val timeStart: String? = null,
    @ColumnInfo(name = "version_content_template")
    val versionContentTemplate: Int? = null,
    @ColumnInfo(name = "date_end")
    val dateEnd: String? = null,
    @ColumnInfo(name = "time_end")
    val timeEnd: String? = null,

    @PrimaryKey
    @ColumnInfo(name = "campaign_id")
    val campaignId: Int = 0
) {
    fun toDomain() = CampaignScheduleDomain(
        id = campaignId,
        name = campaignName,
        dateStart = dateStart,
        templateId = contentTemplateId,
        timeStart = timeStart,
        templateVersion = versionContentTemplate,
        dateEnd = dateEnd,
        timeEnd = timeEnd
    )
}