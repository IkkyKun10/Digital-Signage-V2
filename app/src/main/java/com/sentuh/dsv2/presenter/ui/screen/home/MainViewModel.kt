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
import com.sentuh.dsv2.domain.use_case.MediaAnalyticsUseCase
import com.sentuh.dsv2.presenter.ui.event.HomeEvent
import com.sentuh.dsv2.presenter.ui.state.MainState
import com.sentuh.dsv2.presenter.ui.state.UpdateAppEvent
import com.sentuh.dsv2.presenter.ui.state.UpdateAppEvent.*
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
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

/**
 * @author riezky maisyar
 */

@HiltViewModel
class MainViewModel @Inject constructor(
    private val useCase: DSignageUseCase,
    private val dataStore: DSignageDataStore,
    private val mediaAnalyticsUseCase: MediaAnalyticsUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private var idDevice by mutableStateOf("0")
    private var webSocketUrl by mutableStateOf("")
    private var hostUrl by mutableStateOf("")
    private var urlUpdateApk by mutableStateOf("")
    private var mWebSocketClient: WebSocketClient? = null
    private val listResource = mutableListOf<DataResource>()
    private var webSocketDomain: WebSocketDomain? = null
    private val _mainState = MutableStateFlow(MainState())

    val mainState = _mainState
        .onStart {
            delay(2000L) // Delay to ensure webSocketDomain is initialized
            getTemplateInfo()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = MainState()
        )

    private var _contentMediaData = MutableStateFlow(DownloadContentDomain())
    val contentMediaData = _contentMediaData.asStateFlow()
    var isLoadingApp by mutableStateOf(false)
        private set

    private val _loadingUpdateAppState = Channel<UpdateAppEvent>()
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
                                _loadingUpdateAppState.send(
                                    UpdateProgressAppState(
                                        progress = it,
                                        message = "Sedang Mengunduh Aplikasi, Harap tunggu!"
                                    )
                                )
                            } else {
                                _loadingUpdateAppState.send(
                                    FinishedUpdate(
                                        message = "Berhasil Mengunduh Aplikasi!"
                                    )
                                )
                            }
                        }
                    } else {
                        _loadingUpdateAppState.send(
                            FailedUpdate(
                                message = "Url Update Tidak Ditemukan"
                            )
                        )
                        Log.e(TAG, "UpdateApplication: url is empty")
                    }
                }
            }

            HomeEvent.RefreshTemplate -> {
                getTemplateInfo()
            }

            is HomeEvent.InsertMediaItemToEntity -> {
                viewModelScope.launch {
                    mediaAnalyticsUseCase.insertMediaAnalyticsToLocal(event.mediaItem)
                }
            }

            HomeEvent.OnSearchClicked -> {
                getSearchTemplate(
                    searchQuery = _mainState.value.searchQuery
                )
            }

            is HomeEvent.OnSearchQueryChange -> {
                _mainState.update { state ->
                    state.copy(
                        searchQuery = event.query
                    )
                }
            }

            is HomeEvent.onPickTemplateResult -> {
                viewModelScope.launch {
                    Log.d(TAG, "onPickTemplateResult: ${event.templateId}")
                    pickTemplateFromServer(event.templateId)
                }
            }
        }
    }

    private fun subscribeToChannelWS(wsUrl: String, idDevice: String) {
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

            listenWebsocket(wsUrl, data)
        } else {
            Log.e("MainViewModel", "Subscribe to channel failed")
        }
    }

    private suspend fun validateToTriggerDownloadContent(
        version: Int?,
        idDevice: Int,
        mapping: WebSocketDomain
    ) {
        if (version == null) {
            Log.e(TAG, "validateToTriggerDownloadContent: version is null")
            return
        }

        if (version != (webSocketDomain?.data?.version ?: -1)) {
            useCase.insertWebSocketEventToLocal(mapping, idDevice)
            FileUtils.saveConfigFromSocketToInternalStorage(mapping)
            println("getDownloadContent sebelum Dipanggil")
            getDownloadContent(mapping.data?.templateId.toString())
        }
    }

    private suspend fun getDownloadContent(
        templateId: String,
        fromChangeTemplate: Boolean = false
    ) {
        if (hostUrl.isNotEmpty()) {
            Log.d("MainViewModel", "getDownloadContent: $hostUrl")
            useCase.getDownloadContentMedia(
                hostUrl = hostUrl,
                idContent = templateId,
                idDevice = idDevice,
                fromChangeTemplate = fromChangeTemplate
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
            if (layoutDomain.backgroundImageUrl.isNullOrEmpty().not()) {
                useCase.downloadFileContent(
                    urlDownload = hostUrl + layoutDomain.backgroundImageUrl,
                    nameFile = layoutDomain.backgroundImage ?: (layoutDomain.name.orEmpty() + ".jpg"),
                    context = context,
                    onFinish = {
                        println("Download selesai: $it")
                    }
                )
                listResource.add(
                    DataResource(
                        name = layoutDomain.backgroundImage ?: (layoutDomain.name.orEmpty() + ".jpg"),
                        urlResource = layoutDomain.backgroundImageUrl
                    )
                )
            }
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

        dataContent?.let { dataContent ->
            useCase.insertDownloadContentMediaToLocal(dataContent, idDevice)
            FileUtils.insertDownloadContentResponseToInternalStorage(dataContent)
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
        _loadingUpdateAppState.send(UpdateAppEvent.FinishedDownloadContent)
    }

    private fun listenWebsocket(
        wsUrl: String,
        data: SubscribeToChannelModel
    ) = viewModelScope.launch(Dispatchers.Main) {
        useCase.connectForContentDSignageWebSockets(wsUrl, data).collectLatest {
            println("Listen socket => $it")
            val json = Json { ignoreUnknownKeys = true }
            val dataItem = it.data?.let { data -> json.decodeFromString<DataWebSocket>(data) }
            val mappingWsDomain = it.toDomain(dataItem = dataItem)
            Log.d("MainViewModel", "mapping -> $mappingWsDomain")

            launch {
                if (mappingWsDomain.event != MESSAGE_SUCCESS_SUBSCRIBE && mappingWsDomain.event != MESSAGE_CONNECTION_SUCCESS) {
                    validateToTriggerDownloadContent(
                        mappingWsDomain.data?.version,
                        dataItem?.deviceId ?: idDevice.toInt(),
                        mappingWsDomain
                    )
                }
            }

            launch {
                mappingWsDomain.data?.templateId?.let { idContent ->
                    dataStore.setTemplateId(idContent.toString())
                }
                Log.d("MainViewModel", "templateId from socket connection: ${mappingWsDomain.data?.templateId}")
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

    fun getListResourceContent(): List<File> {
        return File(FileUtils.dirResource).listFiles()?.toList() ?: emptyList()
    }

    private fun getTemplateInfo() = viewModelScope.launch(Dispatchers.IO) {
        useCase.getTemplateInfo(
            hostUrl = hostUrl,
            templateId = dataStore
                .templateId
                .firstOrNull()
                ?.trim()
                ?.toIntOrNull() ?: (webSocketDomain?.data?.templateId ?: 0)
        ).collectLatest { result ->
            result.onLoading {
                Log.d(TAG, "getTemplateInfo: Loading")
            }.onSuccess { templateInfo ->
                Log.d(TAG, "getTemplateInfo: Success $templateInfo")
                _mainState.update { state ->
                    state.copy(
                        template = templateInfo?.template ?: state.template,
                    )
                }
            }.onFailure { _, msg, _ ->
                Log.e(TAG, "getTemplateInfo: Error $msg")
            }
        }
    }

    private fun getSearchTemplate(
        searchQuery: String
    ) = viewModelScope.launch {
        useCase.getSearchTemplate(
            hostUrl = hostUrl,
            searchQuery = searchQuery,
            token = dataStore.token.firstOrNull() ?: ""
        ).collectLatest { result ->
            result
                .onLoading {
                    isLoadingApp = true
                }
                .onSuccess { templateList ->
                    isLoadingApp = false
                    Log.d(TAG, "getSearchTemplate: Success $templateList")
                    _mainState.update { state ->
                        state.copy(
                            listTemplate = templateList?.data ?: emptyList(),
                        )
                    }
                }
                .onFailure { _, msg, _ ->
                    isLoadingApp = false
                    Log.e(TAG, "getSearchTemplate: Error $msg")
                }
        }
    }

    private suspend fun pickTemplateFromServer(templateId: Int) = useCase.getTemplateInfo(
        hostUrl = hostUrl,
        templateId = templateId
    ).collectLatest { result ->
        result
            .onLoading {
                isLoadingApp = true
            }
            .onSuccess { templateInfo ->
                isLoadingApp = false
                val templateId = templateInfo?.template?.id ?: templateId
                Log.d(TAG, "pickTemplateFromServer: Success $templateInfo")
                dataStore.setTemplateId(templateId.toString())
                _mainState.update { state ->
                    state.copy(
                        template = templateInfo?.template ?: state.template,
                    )
                }
                getDownloadContent(
                    templateId = templateId.toString(),
                    fromChangeTemplate = true
                )
            }
            .onFailure { _, msg, _ ->
                isLoadingApp = false
                Log.e(TAG, "pickTemplateFromServer: Error $msg")
            }
    }


    private suspend fun getAllTemplate() = withContext(Dispatchers.IO) {
        useCase.getSearchTemplate(
            hostUrl = hostUrl,
            searchQuery = "",
            token = dataStore.token.firstOrNull() ?: ""
        ).collectLatest { result ->
            result
                .onSuccess { templateList ->
                    Log.d(TAG, "getSearchTemplate: Success $templateList")
                    _mainState.update { state ->
                        state.copy(
                            listTemplate = templateList?.data ?: emptyList(),
                        )
                    }
                }
                .onFailure { _, msg, _ ->
                    Log.e(TAG, "getSearchTemplate: Error $msg")
                }
        }
    }

    init {
        combine(
            dataStore.webSocketUrl.distinctUntilChanged(),
            dataStore.idDevice.distinctUntilChanged(),
            dataStore.urlHostSignage.distinctUntilChanged(),
            dataStore.urlDownloadUpdateApk.distinctUntilChanged()
        ) { webSocketUrl, idDevice, hostUrl, urlUpdateApk ->
            Log.d("MainViewModel", "webSocketUrl: $webSocketUrl")
            Log.d("MainViewModel", "idDevice: $idDevice")

            if (webSocketUrl.isEmpty() && idDevice.isNotEmpty()) {
                // Possible lead to unstable performance or mistake logic
                getPusherFromServer(idDevice)
            } else if (webSocketUrl.isNotEmpty() && idDevice.isNotEmpty()) {
                subscribeToChannelWS(webSocketUrl, idDevice)
            }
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
        }.flowOn(Dispatchers.IO)
            .launchIn(viewModelScope)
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

                launch {
                    delay(2000L)
                    getAllTemplate()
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