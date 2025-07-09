package com.sentuh.dsv2.data.remote.ws

import com.google.gson.Gson
import com.sentuh.dsv2.data.remote.model.WebSocketDto
import com.sentuh.dsv2.domain.model.SubscribeToChannelModel
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.client.request.url
import io.ktor.websocket.Frame
import io.ktor.websocket.WebSocketSession
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.serialization.json.Json
import javax.inject.Inject

/**
 * @author riezky maisyar
 */

class WebSocketDataSource @Inject constructor(
    private val httpClient: HttpClient
) {
    private var session: WebSocketSession? = null

    suspend fun initWebSocket(wsUrl: String) {
        session = httpClient.webSocketSession {
            url {
                url(wsUrl)
            }
        }
    }

    fun connectForContentDSignageWebSockets(
        wsUrl: String,
        data: SubscribeToChannelModel
    ) : Flow<WebSocketDto> {
        return flow {
            session = httpClient.webSocketSession {
                url {
                    url(wsUrl)
                }
            }

            if (session == null) {
                throw Exception("Socket is not initialized")
            }

            subscribeToChannel(data)

            val stateResult = session!!
                .incoming
                .consumeAsFlow()
                .filterIsInstance<Frame.Text>()
                .mapNotNull { Json.decodeFromString(WebSocketDto.serializer(), it.readText()) }

            emitAll(stateResult)
        }
    }

    private suspend fun subscribeToChannel(data: SubscribeToChannelModel) {
        val gson = Gson()
        val message = gson.toJson(data)
        session!!.outgoing.send(Frame.Text(message))
        println("Subscribe to channel success\nmessage => $message")
    }

    suspend fun close() {
        session?.close()
        session = null
    }
}