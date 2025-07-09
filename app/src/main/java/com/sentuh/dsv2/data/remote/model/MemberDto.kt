package com.sentuh.dsv2.data.remote.model

import com.sentuh.dsv2.domain.model.MemberDomain
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class MemberDto(

    @SerialName("id")
    val id: Int? = null,

    @SerialName("campaign_id")
    val campaignId: Int? = null,

    @SerialName("template_id")
    val templateId: Int? = null,

    @SerialName("running_date")
    val runningDate: String? = null,

    @SerialName("time_start")
    val timeStart: String? = null,

    @SerialName("time_finish")
    val timeFinish: String? = null,

    @SerialName("duration")
    val duration: Int? = null,

    @SerialName("status")
    val status: String? = null,

    @SerialName("updated_by")
    val updatedBy: Int? = null,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null
) {
    fun toDomain() = MemberDomain(
        id = id,
        campaignId = campaignId,
        templateId = templateId,
        runningDate = runningDate,
        timeStart = timeStart,
        timeFinish = timeFinish,
        duration = duration,
        status = status,
        updatedBy = updatedBy,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}