package com.sentuh.dsv2.presenter.ui.screen.home

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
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
import com.sentuh.dsv2.presenter.ui.event.HomeEvent
import com.sentuh.dsv2.presenter.ui.state.LoadingState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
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

/**
 * @author riezky maisyar
 */

@HiltViewModel
class MainViewModel @Inject constructor(
    private val useCase: DSignageUseCase,
    private val dataStore: DSignageDataStore,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private var idDevice by mutableStateOf("0")
    private var webSocketUrl by mutableStateOf("")
    private var hostUrl by mutableStateOf("")
    private var urlUpdateApk by mutableStateOf("")
    private var mWebSocketClient: WebSocketClient? = null
    private val listResource = mutableListOf<DataResource>()
    private var webSocketDomain: WebSocketDomain? = null

    private var _contentMediaData = MutableStateFlow(DownloadContentDomain())
    val contentMediaData = _contentMediaData.asStateFlow()
    var isLoadingApp by mutableStateOf(false)
        private set

    private val _loadingUpdateAppState = Channel<LoadingState>()
    val loadingUpdateAppState = _loadingUpdateAppState.receiveAsFlow()

    fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.RefreshContent -> {
                viewModelScope.launch {
                    webSocketDomain?.data?.templateId?.let {
                        getDownloadContent(
                            it.toString()
                        )
                    } ?: Log.e("MainViewModel", "Template Id or idContent is null")
                }
            }

            HomeEvent.UpdateApplication -> {
                viewModelScope.launch {
                    if (urlUpdateApk.isNotEmpty()) {
                        useCase.downloadAndInstallUpdateDevice(urlUpdateApk).collect {
                            if (it > 0f && it < 1f) {
                                _loadingUpdateAppState.send(LoadingState(isLoading = true, progress = it))
                            } else {
                                _loadingUpdateAppState.send(LoadingState(isLoading = false, progress = it))
                            }
                        }
                    } else {
                        Log.e(TAG, "UpdateApplication: url is empty")
                    }
                }
            }
        }
    }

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
        if (version != (webSocketDomain?.data?.version ?: -1)) {
            useCase.insertWebSocketEventToLocal(mapping, idDevice)
            FileUtils.saveConfigFromSocketToInternalStorage(mapping)
            println("getDownloadContent sebelum Dipanggil")
            getDownloadContent(mapping.data?.templateId.toString())
        }
    }

    private suspend fun getDownloadContent(
        idContent: String
    ) {
        if (hostUrl.isNotEmpty()) {
            Log.d("MainViewModel", "getDownloadContent: $hostUrl")
            useCase.getDownloadContentMedia(
                hostUrl,
                idContent,
                idDevice
            ).collect { result ->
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
            println("getDownloadContent Setelah Dipanggil")
        }
    }

    private suspend fun downloadContentWithFiltering(
        dataContent: DownloadContentDomain?
    ) {
        println("Loading Dimulai .....")
        isLoadingApp = true
        listResource.clear()
        dataContent?.listLayout?.forEachIndexed { idxListLayout, layoutDomain ->
            /*if (layoutDomain.backgroundImageUrl.isNullOrEmpty().not()) {
                useCase.downloadFileContent(
                    urlDownload = hostUrl + layoutDomain.backgroundImageUrl,
                    nameFile = layoutDomain.name.orEmpty() + ".jpg",
                    context = context,
                    onFinish = {
                        println("Download selesai: $it")
                    }
                )
                listResource.add(
                    DataResource(
                        name = layoutDomain.name.orEmpty() + ".jpg",
                        urlResource = layoutDomain.backgroundImageUrl.orEmpty()
                    )
                )
            }*/
            layoutDomain.data?.forEachIndexed { _, dataDomain ->
                dataDomain.resources?.forEach { resource ->
                    if (resource.urlResource != null
                        && resource.resource != null
                    ) {
                        useCase.downloadFileContent(
                            urlDownload = hostUrl + resource.urlResource,
                            nameFile = if (resource.resource.endsWith(".website")) {
                                resource.resource + ".html"
                            } else resource.resource,
                            context = context,
                            onFinish = {
                                println("Download selesai: $it")
                            }
                        )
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

        dataContent?.let {
            useCase.insertDownloadContentMediaToLocal(it, idDevice)
        }

        val mapping = File(FileUtils.dirResource)
        val listFileResourceStorage = mapping.listFiles()?.map { it.name }

        val oldFiles = listFileResourceStorage?.filterNot { it in listResource.map { res -> res.name } }
        Log.e("MainViewModel", "oldFiles: $oldFiles")
        if (oldFiles?.isNotEmpty() == true) {
            oldFiles.forEach { resourceName ->
                val file = File(FileUtils.dirResource, resourceName)
                if (file.delete()) {
                    Log.e(TAG, "oldFiles Delete: ${file.name} Success")
                } else {
                    Log.e(TAG, "oldFiles Delete: ${file.name} Failed")
                }
            }
        }

        println("Loading berakhir ....")
        isLoadingApp = false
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
                        dataItem?.deviceId ?: idDevice.toInt(),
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

    private fun getPusherFromServer(idDevice: String) = viewModelScope.launch {
        // u can use viewmodelscope or coroutineScope here
        useCase.getPusherFromServer(idDevice).collectLatest {
            println("getPusherFromServer => $it")
        }
    }

    fun getListResourceContent() : List<File> {
        return File(FileUtils.dirResource).listFiles()?.toList() ?: emptyList()
    }

    init {
        combine(
            dataStore.webSocketUrl.distinctUntilChanged(),
            dataStore.idDevice.distinctUntilChanged(),
            dataStore.urlHostSignage.distinctUntilChanged(),
            dataStore.urlDownloadUpdateApk.distinctUntilChanged()
        ) { webSocketUrl, idDevice, hostUrl, urlUpdateApk ->
            if (webSocketUrl.isEmpty() && idDevice.isNotEmpty()) {
                // Possible lead to unstable performance or mistake logic
                getPusherFromServer(idDevice)
            } else {
                useCase.initWebSocket(webSocketUrl)
                delay(500L)
                subscribeToChannelWS(webSocketUrl, idDevice)
                listenWebsocket()
            }
            Log.d("MainViewModel", "webSocketUrl: $webSocketUrl")
            Log.d("MainViewModel", "idDevice: $idDevice")
            this.webSocketUrl = webSocketUrl
            this.hostUrl = hostUrl
            this.urlUpdateApk = urlUpdateApk
            if (idDevice.isNotEmpty()) {
                this.idDevice = idDevice
                useCase.getWebSocketEventFromLocal(this.idDevice)
                    .collectLatest {
                        webSocketDomain = it
                        Log.d(TAG, "webSocketDomainFromLocal: $webSocketDomain")
                    }
            }
        }.launchIn(viewModelScope)
    }

    init {
        viewModelScope.launch {
            supervisorScope {
                launch {
                    FileUtils.initInternalStorageSentuhFolder()
                }

                launch {
                    dataStore.idDevice.collectLatest { idDevice ->
                        useCase.getDownloadContentMediaFromLocal(idDevice).collect { result ->
                            result?.let { data ->
                                _contentMediaData.update { data }
                            }
                            Log.d(TAG, "contentMediaData: ${_contentMediaData.value}")
                        }
                    }
                }

                launch {
                    println("listdir => ${getListResourceContent()}")
                }
            }
        }
    }

    companion object {
        private const val MESSAGE_SUCCESS_SUBSCRIBE = "pusher_internal:subscription_succeeded"
        private const val MESSAGE_CONNECTION_SUCCESS = "pusher:connection_established"
        private const val TAG = "MainViewModel"
    }
}