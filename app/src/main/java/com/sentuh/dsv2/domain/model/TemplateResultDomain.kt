package com.sentuh.dsv2.domain.model

import com.sentuh.dsv2.data.remote.model.DownloadSearchTemplateDto
import com.sentuh.dsv2.data.remote.model.LayoutTemplateDto
import com.sentuh.dsv2.data.remote.model.VersionDto

/**
 * @author riezky maisyar
 */

data class TemplateResultDomain(
    val status: Boolean? = null,
    val message: String? = null,
    val data: List<DataSearchTemplateDomain>? = null
)

data class DataSearchTemplateDomain(
    val id: Int? = null,
    val name: String? = null,
    val description: String? = null,
    val password: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val createdBy: Int? = null,
    val updatedBy: Int? = null,
    val cityId: String? = null,
    val statusApprove: Int? = null,
    val countDownload: Int? = null,
    val countLayout: Int? = null,
    val version: VersionDto? = null,
    val downloads: List<DownloadSearchTemplateDto?>? = null,
    val layouts: List<LayoutTemplateDto>? = null
)