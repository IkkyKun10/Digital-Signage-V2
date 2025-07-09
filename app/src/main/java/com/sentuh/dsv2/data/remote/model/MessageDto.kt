package com.sentuh.dsv2.data.remote.model

import com.sentuh.dsv2.domain.model.MessageDomain
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class MessageDto(
    @SerialName("status")
    val status: Boolean? = null,

    @SerialName("message")
    val message: String? = null,
) {
    fun toDomain() = MessageDomain(
        status = status,
        message = message
    )
}