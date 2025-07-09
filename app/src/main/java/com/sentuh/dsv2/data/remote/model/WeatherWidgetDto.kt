package com.sentuh.dsv2.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherWidgetDto(
    @SerialName("background_color")
    val backgroundColor: String? = null,

    @SerialName("color")
    val color: String? = null,

    @SerialName("size")
    val fontSize: String? = null,
)
