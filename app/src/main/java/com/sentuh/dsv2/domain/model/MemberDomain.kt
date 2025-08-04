package com.sentuh.dsv2.domain.model

import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class MemberDomain(

    val id: Int? = null,

    val campaignId: Int? = null,

    val templateId: Int? = null,

    val runningDate: String? = null,

    val timeStart: String? = null,

    val timeFinish: String? = null,

    val duration: Int? = null,

    val status: String? = null,

    val updatedBy: Int? = null,

    val createdAt: String? = null,

    val updatedAt: String? = null
)