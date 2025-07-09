package com.sentuh.dsv2.data.remote.model

import com.sentuh.dsv2.domain.model.TemplateVersionDomain
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class TemplateVersionDto(
    @SerialName("id")
    val id: Int? = null,

    @SerialName("version")
    val version: Int? = null,

    @SerialName("details")
    val details: String? = null,

    @SerialName("url")
    val url: String? = null,

    @SerialName("template_id")
    val templateId: Int? = null,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null,

    @SerialName("updated_status")
    val updatedStatus: Int? = null
) {
    fun toDomain() = TemplateVersionDomain(
        id = id,
        version = version,
        details = details,
        url = url,
        templateId = templateId,
        createdAt = createdAt,
        updatedAt = updatedAt,
        updatedStatus = updatedStatus
    )
}