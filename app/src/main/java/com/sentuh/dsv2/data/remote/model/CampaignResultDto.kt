package com.sentuh.dsv2.data.remote.model

import com.sentuh.dsv2.domain.model.CampaignResultDomain
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class CampaignResultDto(

    @SerialName("status")
    val status: Boolean? = null,

    @SerialName("message")
    val message: String? = null,

    @SerialName("data")
    val campaigns: List<CampaignDto>? = emptyList(),

    @SerialName("members")
    val members: List<MemberDto?>? = emptyList(),
) {
    fun toDomain() = CampaignResultDomain(
        status = status,
        message = message,
        campaigns = campaigns?.map { it.toDomain() } ?: emptyList(),
        members = members?.map { it?.toDomain() } ?: emptyList()
    )
}