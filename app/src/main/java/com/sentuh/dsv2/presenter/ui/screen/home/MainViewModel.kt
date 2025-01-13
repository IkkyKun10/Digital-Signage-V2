package com.sentuh.dsv2.presenter.ui.screen.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sentuh.dsv2.domain.local_persistent.DSignageDataStore
import com.sentuh.dsv2.domain.model.DataItemSubscribe
import com.sentuh.dsv2.domain.model.DataWebSocket
import com.sentuh.dsv2.domain.model.SubscribeToChannelModel
import com.sentuh.dsv2.domain.use_case.DSignageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.java_websocket.client.WebSocketClient
import org.java_websocket.handshake.ServerHandshake
import org.json.JSONException
import org.json.JSONObject
import java.net.URI
import java.net.URISyntaxException
import javax.inject.Inject

/**
 * @author riezky maisyar
 */

@HiltViewModel
class MainViewModel @Inject constructor(
    private val useCase: DSignageUseCase,
    private val dataStore: DSignageDataStore
) : ViewModel() {

    private var mWebSocketClient: WebSocketClient? = null

    private suspend fun subscribeToChannelWS(wsUrl: String, idDevice: String) {
        if (wsUrl.isNotEmpty() && idDevice.isNotEmpty()) {
            val item = DataItemSubscribe(
                channel = "device-channel.$idDevice"
            )
            val data = SubscribeToChannelModel(
                data = item,
                event = "pusher:subscribe"
            )

            val jsonOptions = Json {
                encodeDefaults = true
                prettyPrint = true
            }

            val json = jsonOptions.encodeToString(data)
            Log.d(MainViewModel::class.simpleName, "json => $json ")

            useCase.subsribeToChannel(data)
        } else {
            println("Subscribe to channel failed")
        }
    }

    private fun listenWebsocket() = viewModelScope.launch {
        useCase.connectForContentDSignageWebSockets().collectLatest {
            println("Listen socket => $it")
            val json = Json { ignoreUnknownKeys = true }
            val dataItem = it.data?.let { data -> json.decodeFromString<DataWebSocket>(data) }
            val mapping = it.toDomain(dataItem = dataItem)
            println("mapping -> $mapping")
        }
    }

    private fun initPusherLocal(wsUrl: String, idDevice: String) = viewModelScope.launch {
        try {
//                    val uri = URI(EndPoints.getWebsocketUrl())
            val uri = URI(wsUrl)

            mWebSocketClient = object : WebSocketClient(uri) {
                override fun onOpen(serverHandshake: ServerHandshake) {
                    Log.e("MainViewModel" + " | Websocket", "Opened")
                    subscribeToChannels(idDevice)
                }

                override fun onMessage(s: String) {
                    Log.e("MainViewModel" + " | Websocket", "onMessage => $s")
                }

                override fun onClose(i: Int, s: String, b: Boolean) {
                    Log.e("MainViewModel" + " | Websocket", "Closed $s")
                }

                override fun onError(e: Exception) {
                    Log.e("MainViewModel" + " | Websocket", "Error " + e.message)
                }
            }

            mWebSocketClient?.connect()
        } catch (e: URISyntaxException) {
            e.printStackTrace()
        }
    }

    private fun subscribeToChannels(idDevice: String) {
        val jsonObject = JSONObject()
        try {
            val channelObject = JSONObject()
            channelObject.put("auth", "")
            channelObject.put("channel", "device-channel.$idDevice")

            jsonObject.put("event", "pusher:subscribe")
            jsonObject.put("data", channelObject)
            val message = jsonObject.toString()

            mWebSocketClient!!.send(message)
        } catch (e: JSONException) {
            Log.e("MainViewModel", e.message!!)
        }
    }

    private suspend fun getPusherFromServer(idDevice: String) =
        useCase.getPusherFromServer(idDevice).collectLatest {
            println("getPusherFromServer => $it")
        }

    init {
        combine(
            dataStore.webSocketUrl.distinctUntilChanged(),
            dataStore.idDevice.distinctUntilChanged()
        ) { webSocketUrl, idDevice ->
            if (webSocketUrl.isEmpty()) {
                getPusherFromServer(idDevice)
            } else {
                useCase.initWebSocket(webSocketUrl)
                delay(500L)
                subscribeToChannelWS(webSocketUrl, idDevice)
                listenWebsocket()
            }
            println("webSocketUrl: $webSocketUrl")
            println("idDevice: $idDevice")
        }.launchIn(viewModelScope)
    }
}