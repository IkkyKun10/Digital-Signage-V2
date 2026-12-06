package com.sentuh.dsv2.domain.model

import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class CampaignScheduleDomain(
    val id: Int? = null,
    val name: String? = null,
    val description: String? = null,
    val tags: String? = null,
    val start: String? = null,
    val finish: String? = null,
    val priority: Int? = null,
    val status: String? = null,
    val createdBy: Int? = null,
    val updatedBy: Int? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val dateStart: String? = null,
    val dateEnd: String? = null,
    val timeStart: String? = null,
    val timeEnd: String? = null,
    val templateId: Int? = 0,
    val templateVersion: Int? = 0,
)