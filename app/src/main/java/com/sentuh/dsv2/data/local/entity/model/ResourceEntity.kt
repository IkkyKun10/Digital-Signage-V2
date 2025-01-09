package com.sentuh.dsv2.data.local.entity.model

import com.sentuh.dsv2.domain.model.ResourceDomain

/**
 * @author riezky maisyar
 */

data class ResourceEntity(
    val button: String? = null,
    val description: String? = null,
    val highlight: String? = null,
    val id: Int? = null,
    val resource: String? = null,
    val urlResource: String? = null,
    val waktu: Int? = null
) {
    fun toDomain() = ResourceDomain(
        button = button,
        description = description,
        highlight = highlight,
        id = id,
        resource = resource,
        urlResource = urlResource,
        waktu = waktu,
    )
}