package com.sentuh.dsv2.domain.model

/**
 * @author riezky maisyar
 */

data class CampaignResultDomain(
    val status: Boolean? = null,
    val message: String? = null,
    val campaigns: List<CampaignDomain>? = emptyList(),
    val members: List<MemberDomain?>? = emptyList(),
)