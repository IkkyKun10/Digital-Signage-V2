package com.sentuh.dsv2.domain.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import androidx.annotation.Keep

@Keep
@Serializable
data class RunningTextDomain(
    @SerialName("background-color")
    val backgroundColor: String? = null,
    @SerialName("font-size")
    val fontSize: String? = null,
    @SerialName("text")
    val text: String? = null,
    @SerialName("text-color")
    val textColor: String? = null
)