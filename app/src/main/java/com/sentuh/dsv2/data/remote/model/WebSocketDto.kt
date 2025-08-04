package com.sentuh.dsv2.data.remote.model

import com.sentuh.dsv2.domain.model.DataWebSocket
import com.sentuh.dsv2.domain.model.CommandWebsocketData
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class WebSocketDto(

	@SerialName("data")
	val data: String? = null,

	@SerialName("channel")
	val channel: String? = null,

	@SerialName("event")
	val event: String? = null,

	val errorMsg: String? = null
) {
	fun toDomain(dataItem: DataWebSocket?) = CommandWebsocketData(
		data = dataItem,
		channel = channel,
		event = event,
	)
}
