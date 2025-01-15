package com.sentuh.dsv2.domain.model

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
)
