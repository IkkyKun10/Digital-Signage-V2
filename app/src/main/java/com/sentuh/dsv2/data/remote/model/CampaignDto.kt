package com.sentuh.dsv2.data.remote.model

import com.sentuh.dsv2.data.local.entity.model.CampaignScheduleEntity
import com.sentuh.dsv2.domain.model.CampaignScheduleDomain
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class CampaignDto(

    @SerialName("campaign_id")
    val id: Int? = null,

    @SerialName("campaign_name")
    val name: String? = null,

    @SerialName("description")
    val description: String? = null,

    @SerialName("tags")
    val tags: String? = null,

    @SerialName("start")
    val start: String? = null,

    @SerialName("finish")
    val finish: String? = null,

    @SerialName("priority")
    val priority: Int? = null,

    @SerialName("status")
    val status: String? = null,

    @SerialName("created_by")
    val createdBy: Int? = null,

    @SerialName("updated_by")
    val updatedBy: Int? = null,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null,

    @SerialName("date_start")
    val dateStart: String? = null,

    @SerialName("date_finish")
    val dateEnd: String? = null,

    @SerialName("time_start")
    val timeStart: String? = null,

    @SerialName("time_end")
    val timeEnd: String? = null,

    @SerialName("content_template_id")
    val templateId: Int? = 0,

    @SerialName("content_template_version")
    val templateVersion: Int? = 0,
) {
    fun toDomain() = CampaignScheduleDomain(
        id = id,
        name = name,
        description = description,
        tags = tags,
        start = start,
        finish = finish,
        priority = priority,
        status = status,
        createdBy = createdBy,
        updatedBy = updatedBy,
        createdAt = createdAt,
        updatedAt = updatedAt,
        dateStart = dateStart,
        dateEnd = dateEnd,
        timeStart = timeStart,
        timeEnd = timeEnd,
        templateId = templateId ?: 0,
        templateVersion = templateVersion ?: 0
    )

    fun toEntity() = CampaignScheduleEntity(
        campaignName = name,
        dateStart = dateStart,
        contentTemplateId = templateId,
        timeStart = timeStart,
        versionContentTemplate = templateVersion,
        dateEnd = dateEnd,
        timeEnd = timeEnd,
        campaignId = id ?: 0,
    )
}