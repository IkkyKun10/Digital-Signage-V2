package com.sentuh.dsv2.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class LayoutTemplateDto(

    @SerialName("id")
    val id: Int? = null,

    @SerialName("name")
    val name: String? = null,

    @SerialName("background_image")
    val backgroundImage: String? = null,

    @SerialName("background_color")
    val backgroundColor: String? = null,

    @SerialName("background_tile")
    val backgroundTile: String? = null,

    @SerialName("width")
    val width: Int? = null,

    @SerialName("height")
    val height: Int? = null,

    @SerialName("duration")
    val duration: Int? = null,

    @SerialName("html_content")
    val htmlContent: String? = null,

    @SerialName("time")
    val time: String? = null,

    @SerialName("template_id")
    val templateId: Int? = null,

    @SerialName("created_by")
    val createdBy: Int? = null,

    @SerialName("updated_by")
    val updatedBy: Int? = null,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null
)