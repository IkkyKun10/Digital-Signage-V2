package com.sentuh.dsv2.data.remote.ws

import android.util.Log
import com.google.gson.Gson
import com.sentuh.dsv2.data.remote.model.WebSocketDto
import com.sentuh.dsv2.data.utils.jsonOption
import com.sentuh.dsv2.domain.model.SubscribeToChannelModel
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.client.request.url
import io.ktor.websocket.Frame
import io.ktor.websocket.WebSocketSession
import io.ktor.websocket.close
import io.ktor.websocket.readReason
import io.ktor.websocket.readText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

/**
 * @author riezky maisyar
 */

class WebSocketDataSource @Inject constructor(
    private val httpClient: HttpClient
) {
    private val pingIntervalSeconds: Long = 60 * 5      // 5 minutes
    private val initialBackoffMillis: Long = 2000   // Backoff awal (ms)
    private val maxBackoffMillis: Long = 30000       // Backoff maksimum (ms)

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

    fun listenSocketWithReConnection(
        wsUrl: String,
        subscribe: SubscribeToChannelModel
    ): Flow<WebSocketDto> {
        return channelFlow {
            var currentBackOff = initialBackoffMillis

            while (isActive) {
                try {
                    httpClient.webSocket(wsUrl) {
                        Log.d(TAG, "listenSocket: DEBUG -> WebSocket is Connected!")
                        currentBackOff = initialBackoffMillis

                        val pingJob = launch {
                            while (isActive) {
                                delay(pingIntervalSeconds.seconds)
                                try {
                                    // Kirim ping (payload bisa kosong atau custom)
                                    send(Frame.Ping(ByteArray(0)))
                                    Log.d("AgentRepository", "DEBUG -> WebSocket ping terkirim")
                                } catch (e: Exception) {
                                    Log.e("AgentRepository", "DEBUG -> Gagal kirim ping: ${e.localizedMessage}")
                                    // Jika gagal mengirim ping, maka session mungkin sudah bermasalah → cancel coroutine ini
                                    cancel("Ping gagal, cancel pingJob", e)
                                }
                            }
                        }

                        val messageSubscribe = jsonOption.encodeToString(subscribe)
                        send(Frame.Text(messageSubscribe))
                        Log.i("AgentRepository", "DEBUG -> WebSocket subscribe terkirim\nmessage => $messageSubscribe")

                        for (frame in incoming) {
                            when (frame) {
                                is Frame.Text -> {
                                    val text = frame.readText()
                                    Log.e(TAG, "listenSocket: Received => $text")

                                    val response = jsonOption.decodeFromString<WebSocketDto>(text)
                                    trySend(response)
                                }

                                is Frame.Close -> {
                                    Log.d(
                                        "AgentRepository",
                                        "DEBUG -> WebSocket menerima frame Close: reason=${frame.readReason()}"
                                    )
                                }

                                else -> {
                                    Log.d(
                                        "AgentRepository",
                                        "DEBUG -> WebSocket menerima frame lain-lain"
                                    )
                                }
                            }
                        }

                        pingJob.cancelAndJoin()
                        Log.e(TAG, "listenSocketWithTryConnection: pingJob is cancel")
                    }
                } catch (e: CancellationException) {
                    e.printStackTrace()
                    // Jika Flow di‐cancel oleh collector, kita keluar loop dan menutup channel
                    Log.e(TAG, "DEBUG -> Collector membatalkan koneksi WebSocket, keluar loop")
                    break
                } catch (e: Exception) {
                    // Koneksi gagal atau terputus error
                    val errorMsg = "WebSocket error: ${e.localizedMessage}"
                    Log.e("AgentRepository", errorMsg)
                    trySend(WebSocketDto(errorMsg = errorMsg))

                    // Tunggu sebelum mencoba reconnect (jika masih isActive)
                    if (!isActive) break

                    // Delay dengan exponential backoff
                    Log.e("AgentRepository", "DEBUG -> Mencoba reconnect dalam ${currentBackOff}ms...")
                    delay(currentBackOff)
                    currentBackOff = (currentBackOff * 2).coerceAtMost(maxBackoffMillis)
                }
            }

            close()
            awaitClose()
        }.flowOn(Dispatchers.IO)
    }

    suspend fun close() {
        session?.close()
        session = null
    }

    companion object {
        private const val TAG = "WebSocketDataSource"
    }
}