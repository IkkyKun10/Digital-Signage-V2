package com.sentuh.dsv2.domain.model

import com.sentuh.dsv2.data.local.entity.model.WebSocketEntity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class CommandWebsocketData(
    val data: DataWebSocket? = null,
    val channel: String? = null,
    val event: String? = null
) {
    fun toEntity(idDevice: Int) = WebSocketEntity(
        data = data,
        channel = channel,
        event = event,
        idDevice = idDevice
    )
}

@Serializable
data class DataWebSocket(
    @SerialName("is_new_content")
    val isNewContent: Boolean? = null,
    @SerialName("device_id")
    val deviceId: Int? = null,
    @SerialName("template_id")
    val templateId: Int? = null,
    @SerialName("is_campaign")
    val isCampaign: Boolean? = null,
    @SerialName("version")
    val version: Int? = null,
    @SerialName("command")
    val command: String? = null,
    @SerialName("socket_id")
    val socketId: String? = null,
    @SerialName("activity_timeout")
    val activityTimeout: Int? = null
)