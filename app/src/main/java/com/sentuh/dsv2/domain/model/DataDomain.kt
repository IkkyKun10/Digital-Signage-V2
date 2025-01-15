package com.sentuh.dsv2.domain.model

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
)