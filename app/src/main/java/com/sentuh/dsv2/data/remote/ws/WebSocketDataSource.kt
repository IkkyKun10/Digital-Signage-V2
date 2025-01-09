package com.sentuh.dsv2.data.remote.ws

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
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

/**
 * @author riezky maisyar
 */

class WebSocketDataSource @Inject constructor(
    private val httpClient: HttpClient
) {
    private var session: WebSocketSession? = null

    fun connectForContentDSignageWebSockets(wsUrl: String) : Flow<String> {
        return flow {
            session = httpClient.webSocketSession {
                url {
                    url(wsUrl)
                }
            }

            val stateResult = session!!
                .incoming
                .consumeAsFlow()
                .filterIsInstance<Frame.Text>()
                .mapNotNull { it.readText() }

            emitAll(stateResult)
        }
    }

    suspend fun subscribeToChannel(data: SubscribeToChannelModel) {
        val message = Json.encodeToString(data)
        session?.outgoing?.send(Frame.Text(message))
    }

    suspend fun close() {
        session?.close()
        session = null
    }
}