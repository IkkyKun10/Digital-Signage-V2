package com.sentuh.dsv2.data.remote.model

import com.sentuh.dsv2.domain.model.DataSearchTemplateDomain
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class DataSearchTemplateDto(

    @SerialName("id")
    val id: Int? = null,

    @SerialName("name")
    val name: String? = null,

    @SerialName("description")
    val description: String? = null,

    @SerialName("password")
    val password: String? = null,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null,

    @SerialName("created_by")
    val createdBy: Int? = null,

    @SerialName("updated_by")
    val updatedBy: Int? = null,

    @SerialName("city_id")
    val cityId: String? = null,

    @SerialName("status_approve")
    val statusApprove: Int? = null,

    @SerialName("count_download")
    val countDownload: Int? = null,

    @SerialName("count_layout")
    val countLayout: Int? = null,

    @SerialName("version")
    val version: VersionDto? = null,

    @SerialName("downloads")
    val downloads: List<DownloadSearchTemplateDto?>? = null,

    @SerialName("layouts")
    val layouts: List<LayoutTemplateDto>? = null
) {
    fun toDomain() = DataSearchTemplateDomain(
        id = id,
        name = name,
        description = description,
        password = password,
        createdAt = createdAt,
        updatedAt = updatedAt,
        createdBy = createdBy,
        updatedBy = updatedBy,
        cityId = cityId,
        statusApprove = statusApprove,
        countDownload = countDownload,
        countLayout = countLayout,
        version = version,
        downloads = downloads ?: emptyList(),
        layouts = layouts ?: emptyList()
    )
}