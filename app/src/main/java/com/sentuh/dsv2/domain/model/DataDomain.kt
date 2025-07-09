package com.sentuh.dsv2.domain.model

import com.sentuh.dsv2.data.local.entity.model.DataEntity
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class DataDomain(
    val description: String? = null,
    val ftype: String? = null,
    val height: String? = null,
    val name: String? = null,
    val resources: List<ResourceDomain>? = null,
    val rot: Int? = null,
    val straight: Boolean? = null,
    val width: String? = null,
    val x: String? = null,
    val y: String? = null,
    val zIndex: Int? = null
) {
    fun toEntity() = DataEntity(
        description = description,
        ftype = ftype,
        height = height,
        name = name,
        resources = resources?.map { it.toEntity() },
        rot = rot,
        straight = straight,
        width = width,
        x = x,
        y = y,
        zIndex = zIndex
    )
}