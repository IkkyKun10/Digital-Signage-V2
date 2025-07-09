package com.sentuh.dsv2.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class DownloadSearchTemplateDto(

    @SerialName("id")
    val id: Int? = null,

    @SerialName("template_id")
    val templateId: Int? = null,

    @SerialName("user_id")
    val userId: Int? = null,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null,
)