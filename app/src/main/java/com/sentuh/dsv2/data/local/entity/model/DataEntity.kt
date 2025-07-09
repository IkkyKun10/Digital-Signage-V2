package com.sentuh.dsv2.data.local.entity.model

import com.sentuh.dsv2.domain.model.DataDomain

/**
 * @author riezky maisyar
 */

data class DataEntity(
    val description: String? = null,
    val ftype: String? = null,
    val height: String? = null,
    val name: String? = null,
    val resources: List<ResourceEntity>? = null,
    val rot: Int? = null,
    val straight: Boolean? = null,
    val width: String? = null,
    val x: String? = null,
    val y: String? = null,
    val zIndex: Int? = null
) {
    fun toDomain() = DataDomain(
        description = description,
        ftype = ftype,
        height = height,
        name = name,
        resources = resources?.map { it.toDomain() },
        rot = rot,
        straight = straight,
        width = width,
        x = x,
        y = y,
        zIndex = zIndex,
    )
}