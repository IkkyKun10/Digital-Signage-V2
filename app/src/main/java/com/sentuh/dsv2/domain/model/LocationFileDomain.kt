package com.sentuh.dsv2.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class LocationFileDomain(
    @SerialName("Date")
    val date: String? = null,

    @SerialName("Latitude")
    val latitude: String? = null,

    @SerialName("Time")
    val time: String? = null,

    @SerialName("Longitude")
    val longitude: String? = null
)