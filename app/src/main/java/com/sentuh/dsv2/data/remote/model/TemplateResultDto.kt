package com.sentuh.dsv2.data.remote.model

import com.sentuh.dsv2.domain.model.TemplateResultDomain
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class TemplateResultDto(

    @SerialName("status")
    val status: Boolean? = null,

    @SerialName("message")
    val message: String? = null,

    @SerialName("data")
    val data: List<DataSearchTemplateDto>? = null
) {
    fun toDomain() = TemplateResultDomain(
        status = status,
        message = message,
        data = data?.map { it.toDomain() } ?: emptyList()
    )
}