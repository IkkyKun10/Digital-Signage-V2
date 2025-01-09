package com.sentuh.dsv2.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class SubscribeToChannelModel(
    val event: String = "pusher:subscribe",
    val data: DataItemSubscribe
)

@Serializable
data class DataItemSubscribe(
    val auth: String = "",
    val channel: String, // "device-channel." + deviceInfo.getId())
)
