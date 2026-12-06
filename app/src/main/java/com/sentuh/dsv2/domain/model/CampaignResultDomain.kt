package com.sentuh.dsv2.domain.model

import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class CampaignResultDomain(
    val status: Boolean? = null,
    val message: String? = null,
    val campaigns: List<CampaignScheduleDomain>? = emptyList(),
    val members: List<MemberDomain>? = emptyList(),
)