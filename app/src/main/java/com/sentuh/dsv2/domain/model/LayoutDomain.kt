package com.sentuh.dsv2.domain.model

import com.sentuh.dsv2.data.local.entity.model.LayoutEntity
import kotlinx.serialization.Serializable

@Serializable
data class LayoutDomain(
    val backgroundColor: String? = null,
    val backgroundImage: String? = null,
    val backgroundImageUrl: String? = null,
    val `data`: List<DataDomain>? = null,
    val description: String? = null,
    val id: Int? = null,
    val name: String? = null,
    val time: String? = null
) {
    fun toEntity(): LayoutEntity {
        return LayoutEntity(
            backgroundColor = backgroundColor,
            backgroundImage = backgroundImage,
            backgroundImageUrl = backgroundImageUrl,
            description = description,
            id = id,
            name = name,
            time = time,
            data = data?.map { it.toEntity() }
        )
    }
}
