package com.sentuh.dsv2.domain.model

/**
 * @author riezky maisyar
 */

data class TemplateVersionDomain(
    val id: Int? = null,
    val version: Int? = null,
    val details: String? = null,
    val url: String? = null,
    val templateId: Int? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val updatedStatus: Int? = null
)