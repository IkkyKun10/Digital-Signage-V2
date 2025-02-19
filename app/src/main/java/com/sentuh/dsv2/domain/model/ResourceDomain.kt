package com.sentuh.dsv2.domain.model

import com.sentuh.dsv2.data.local.entity.model.ResourceEntity
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class ResourceDomain(
    val button: String? = null,
    val description: String? = null,
    val highlight: String? = null,
    val id: Int? = null,
    val resource: String? = null,
    val urlResource: String? = null,
    val waktu: Int? = null
) {
    fun toEntity() = ResourceEntity(
        button = button,
        highlight = highlight,
        resource = resource,
        waktu = waktu,
        description = description,
        urlResource = urlResource,
        id = id,
    )
}