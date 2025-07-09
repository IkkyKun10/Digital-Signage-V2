package com.sentuh.dsv2.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class ClockDateWidget(
    @SerialName("background-color")
    var backgroundColor: String? = null,

    @SerialName("text-color")
    var textColor: String? = null,

    @SerialName("color")
    var color: String? = null,

    @SerialName("font-size")
    var fontSize: String? = null,

    @SerialName("size")
    var size: String? = null,

    @SerialName("content")
    var content: String? = null,
)