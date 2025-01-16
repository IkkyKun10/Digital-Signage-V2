package com.sentuh.dsv2.presenter.ui.screen.home

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sentuh.dsv2.data.utils.FileUtils
import com.sentuh.dsv2.domain.local_persistent.DSignageDataStore
import com.sentuh.dsv2.domain.model.DataItemSubscribe
import com.sentuh.dsv2.domain.model.DataResource
import com.sentuh.dsv2.domain.model.DataWebSocket
import com.sentuh.dsv2.domain.model.DownloadContentDomain
import com.sentuh.dsv2.domain.model.SubscribeToChannelModel
import com.sentuh.dsv2.domain.model.WebSocketDomain
import com.sentuh.dsv2.domain.use_case.DSignageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.java_websocket.client.WebSocketClient
import org.java_websocket.handshake.ServerHandshake
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.net.URI
import java.net.URISyntaxException
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

/**
 * @author riezky maisyar
 */

@HiltViewModel
class MainViewModel @Inject constructor(
    private val useCase: DSignageUseCase,
    private val dataStore: DSignageDataStore,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private var idDevice by mutableIntStateOf(0)
    private var webSocketUrl by mutableStateOf("")
    private var hostUrl by mutableStateOf("")
    private var mWebSocketClient: WebSocketClient? = null
    private val listResource = mutableListOf<DataResource>()
    private var webSocketDomain: WebSocketDomain? = null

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
            Log.e("MainViewModel", "Subscribe to channel failed")
        }
    }

    private suspend fun validateToTriggerDownloadContent(
        version: Int?,
        idDevice: Int,
        mapping: WebSocketDomain
    ) {
        if (webSocketDomain != null) {
            if (version != webSocketDomain?.data?.version) {
                useCase.insertWebSocketEventToLocal(mapping, idDevice)
                FileUtils.saveConfigFromSocketToInternalStorage(mapping)
                getDownloadContent(mapping.data?.templateId.toString())
            }
        }
    }

    private fun getDownloadContent(
        idContent: String
    ) = viewModelScope.launch {
        if (hostUrl.isNotEmpty()) {
            useCase.getDownloadContentMedia(
                hostUrl,
                idContent,
                idDevice.toString()
            ).collectLatest { result ->
                result
                    .onLoading {

                    }
                    .onSuccess { dataContent ->
                        downloadContentWithFiltering(dataContent)
                    }
                    .onFailure { _, msg, _ ->
                        Log.e("MainViewModel", "Error getDownloadContent: $msg")
                    }
            }
        }
    }

    private fun downloadContentWithFiltering(
        dataContent: DownloadContentDomain?
    ) = viewModelScope.launch(Dispatchers.IO) {
        println("Loading Dimulai .....")
        dataContent?.listLayout?.forEachIndexed { idxListLayout, layoutDomain ->
            layoutDomain.data?.forEachIndexed { _, dataDomain ->
                dataDomain.resources?.forEach { resource ->
                    if (resource.urlResource != null
                        && resource.resource != null
                    ) {
                        listResource.add(
                            DataResource(
                                name = if (resource.resource.endsWith(".website")) {
                                    resource.resource + ".html"
                                } else resource.resource,
                                urlResource = resource.urlResource
                            )
                        )
                    }
                }
            }
        }

//        val mapping = File(FileUtils.dirResource)
//        val listFileResourceStorage = mapping.listFiles()?.map { it.name }
//
//        val commonFiles = listResource.filterNot { it.name in listFileResourceStorage.orEmpty() }
//        Log.i("MainViewModel", "commonFiles: $commonFiles")
//        commonFiles.forEach { resource ->
//            useCase.downloadFileContent(
//                urlDownload = hostUrl + resource.urlResource,
//                nameFile = resource.name,
//                context = context,
//                onFinish = {
//                    println("Download selesai: $it")
//                }
//            )
//        }
//
//        withContext(Dispatchers.Main) {
//            Log.i("MainViewModel", "listResource: $listResource")
//            println("Loading berakhir ....")
//            listResource.clear()
//        }
    }

    private fun listenWebsocket() = viewModelScope.launch {
        useCase.connectForContentDSignageWebSockets().collectLatest {
            println("Listen socket => $it")
            val json = Json { ignoreUnknownKeys = true }
            val dataItem = it.data?.let { data -> json.decodeFromString<DataWebSocket>(data) }
            val mapping = it.toDomain(dataItem = dataItem)
            Log.d("MainViewModel", "mapping -> $mapping")

            launch {
                if (mapping.event != MESSAGE_SUCCESS_SUBSCRIBE && mapping.event != MESSAGE_CONNECTION_SUCCESS) {
                    validateToTriggerDownloadContent(
                        mapping.data?.version,
                        dataItem?.deviceId ?: idDevice,
                        mapping
                    )
                }
            }

            launch {
                mapping.data?.templateId?.let { idContent ->
                    dataStore.setIdContent(idContent.toString())
                }
                Log.d("MainViewModel", "templateId: ${mapping.data?.templateId}")
            }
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
            dataStore.idDevice.distinctUntilChanged(),
            dataStore.urlHostSignage.distinctUntilChanged(),
        ) { webSocketUrl, idDevice, hostUrl ->
            if (webSocketUrl.isEmpty()) {
                getPusherFromServer(idDevice)
            } else {
                useCase.initWebSocket(webSocketUrl)
                delay(500L)
                subscribeToChannelWS(webSocketUrl, idDevice)
                listenWebsocket()
            }
            Log.d("MainViewModel", "webSocketUrl: $webSocketUrl")
            Log.d("MainViewModel", "idDevice: $idDevice")
            if (idDevice.isNotEmpty()) {
                this.idDevice = idDevice.toInt()
                useCase.getWebSocketEventFromLocal(this.idDevice.toString())
                    .collectLatest {
                        webSocketDomain = it
                    }
            }
            if (webSocketUrl.isNotEmpty()) {
                this.webSocketUrl = webSocketUrl
            }
            if (hostUrl.isNotEmpty()) {
                this.hostUrl = hostUrl
            }
        }.launchIn(viewModelScope)
    }

    init {
        viewModelScope.launch {
            FileUtils.initInternalStorageSentuhFolder()
        }
    }

    companion object {
        private const val MESSAGE_SUCCESS_SUBSCRIBE = "pusher_internal:subscription_succeeded"
        private const val MESSAGE_CONNECTION_SUCCESS = "pusher:connection_established"
        private const val TAG = "MainViewModel"
    }
}