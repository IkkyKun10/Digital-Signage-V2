package com.sentuh.dsv2.data.local.entity.model

import com.sentuh.dsv2.domain.model.LayoutDomain

/**
 * @author riezky maisyar
 */

data class LayoutEntity(
    val backgroundColor: String? = null,
    val backgroundImage: String? = null,
    val backgroundImageUrl: String? = null,
    val `data`: List<DataEntity>? = null,
    val description: String? = null,
    val id: Int? = null,
    val name: String? = null,
    val time: String? = null
) {
    fun toDomain() = LayoutDomain(
        backgroundColor = backgroundColor,
        backgroundImage = backgroundImage,
        backgroundImageUrl = backgroundImageUrl,
        data = data?.map { it.toDomain() },
        description = description,
        id = id,
        name = name,
        time = time
    )
}

