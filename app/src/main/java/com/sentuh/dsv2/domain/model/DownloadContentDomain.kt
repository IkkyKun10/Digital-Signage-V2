package com.sentuh.dsv2.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class DownloadContentDomain(
    val id: Int? = 0,
    val campaignId: String? = null,
    val contentTemplateId: Int? = null,
    val isCampaign: Boolean? = null,
    val listLayout: List<LayoutDomain>? = null,
    val message: String? = null,
    val status: Boolean? = null
)
