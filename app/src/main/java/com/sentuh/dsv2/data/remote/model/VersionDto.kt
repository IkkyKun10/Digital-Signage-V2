package com.sentuh.dsv2.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class VersionDto(
    @SerialName("version")
    val version: String? = null,
    @SerialName("details")
    val details: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null,
    @SerialName("template_id")
    val templateId: Int? = null,
    @SerialName("url")
    val url: String? = null
)