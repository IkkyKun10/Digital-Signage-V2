package com.sentuh.dsv2.data.local.entity.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sentuh.dsv2.domain.model.DataWebSocket
import com.sentuh.dsv2.domain.model.CommandWebsocketData

/**
 * @author riezky maisyar
 */

@Entity(tableName = "data_websocket")
data class WebSocketEntity(
    @Embedded
    val data: DataWebSocket? = null,
    val channel: String? = null,
    val event: String? = null,
    @PrimaryKey val idDevice: Int = 0
) {
    fun toDomain() = CommandWebsocketData(
        data = data,
        channel = channel,
        event = event
    )
}
