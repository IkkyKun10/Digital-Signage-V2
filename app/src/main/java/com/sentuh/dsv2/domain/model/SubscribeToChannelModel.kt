package com.sentuh.dsv2.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SubscribeToChannelModel(
    @SerialName("event")
    val event: String = "pusher:subscribe",
    @SerialName("data")
    val data: DataItemSubscribe
)

@Serializable
data class DataItemSubscribe(
    val auth: String = "", // ajnsQFyrsYIHIkzDivchuKpbqStfDBDx
    val channel: String, // "device-channel." + deviceInfo.getId())
)
