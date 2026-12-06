package com.sentuh.dsv2.presenter

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.util.fastForEach
import androidx.compose.ui.util.fastForEachIndexed
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sentuh.dsv2.data.utils.FileUtils
import com.sentuh.dsv2.data.utils.UsbHelper
import com.sentuh.dsv2.data.utils.jsonOption
import com.sentuh.dsv2.data.utils.unZip
import com.sentuh.dsv2.domain.local_persistent.DSignageDataStore
import com.sentuh.dsv2.domain.model.CommandWebsocketData
import com.sentuh.dsv2.domain.model.DataItemSubscribe
import com.sentuh.dsv2.domain.model.DataResource
import com.sentuh.dsv2.domain.model.DataWebSocket
import com.sentuh.dsv2.domain.model.DownloadContentDomain
import com.sentuh.dsv2.domain.model.SubscribeToChannelModel
import com.sentuh.dsv2.domain.model.migration.ConfigDto
import com.sentuh.dsv2.domain.model.migration.ViewsDto
import com.sentuh.dsv2.domain.use_case.CampaignUseCase
import com.sentuh.dsv2.domain.use_case.DSignageUseCase
import com.sentuh.dsv2.domain.use_case.MediaAnalyticsUseCase
import com.sentuh.dsv2.presenter.ui.event.HomeEvent
import com.sentuh.dsv2.presenter.ui.state.HomeState
import com.sentuh.dsv2.presenter.ui.state.MainState
import com.sentuh.dsv2.presenter.ui.state.UpdateAppEvent
import com.sentuh.dsv2.presenter.ui.state.UpdateAppEvent.*
import com.sentuh.dsv2.presenter.utils.AppUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import me.jahnen.libaums.core.fs.UsbFile
import org.java_websocket.client.WebSocketClient
import org.java_websocket.handshake.ServerHandshake
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.net.URI
import java.net.URISyntaxException
import java.time.LocalDateTime
import javax.inject.Inject
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * @author riezky maisyar
 */

@HiltViewModel
class MainViewModel @Inject constructor(
    private val useCase: DSignageUseCase,
    private val dataStore: DSignageDataStore,
    private val mediaAnalyticsUseCase: MediaAnalyticsUseCase,
    private val campaignUseCase: CampaignUseCase,
    private val ioDispatcher: CoroutineDispatcher,
    private val usbHelper: UsbHelper,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private var deviceId by mutableStateOf("0")
    private var webSocketUrl by mutableStateOf("")
    private var hostUrl by mutableStateOf("")
    private var urlUpdateApk by mutableStateOf("")
    private var mWebSocketClient: WebSocketClient? = null
    private val listResource = mutableListOf<DataResource>()
    private var commandWebsocketData: CommandWebsocketData? = null
    private val _homeState = MutableStateFlow(HomeState())

    private val _timeNowFromServer = MutableStateFlow(LocalDateTime.now())
    val timeNowFromServer = _timeNowFromServer.asStateFlow()

    val homeState = _homeState
        .onStart {
            delay(2000L) // Delay to ensure webSocketDomain is initialized
            getTemplateInfo()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Companion.WhileSubscribed(5000L),
            initialValue = HomeState()
        )

    private var _state = MutableStateFlow(MainState())
    val state = _state.asStateFlow()
    var isLoadingApp by mutableStateOf(false)
        private set

    private val _eventUpdateState = Channel<UpdateAppEvent>()
    val eventsUpdateAppState = _eventUpdateState.receiveAsFlow()

    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.OnSaveCurrentContentToInternalStorage -> {
                viewModelScope.launch {
                    val currentContent = event.currentContent
                    val destinationFile = File(FileUtils.dirFaceDetection, "fd.txt")
                    useCase.saveCurrentContentToInternalStorage(
                        dataContent = currentContent,
                        file = destinationFile
                    )
                }
            }

            HomeEvent.RefreshContent -> {
                viewModelScope.launch {
                    commandWebsocketData?.data?.templateId?.let {
                        getDownloadContent(
                            it.toString(),
                            fromChangeTemplate = true
                        )
                    } ?: run {
                        if (deviceId == "0") {
                            Log.e(TAG, "RefreshContent: idDevice is 0, cannot get templateId")
                            Toast.makeText(
                                context,
                                "ID Device is Empty, cannot get Content",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@launch
                        }

                        val templateId = dataStore
                            .templateId
                            .first()

                        if (templateId.isBlank()) {
                            Log.e(TAG, "RefreshContent: templateId is blank, cannot get content")
                            Toast.makeText(
                                context,
                                "Template ID is blank or null, cannot get content",
                                Toast.LENGTH_LONG
                            ).show()
                            return@launch
                        }

                        Log.d(
                            TAG,
                            "RefreshContent: templateId null from webSocketDomain, this templateId from datastore $templateId"
                        )

                        getDownloadContent(
                            templateId = templateId,
                            fromChangeTemplate = true
                        )
                    }
                }
            }

            HomeEvent.UpdateApplication -> {
                viewModelScope.launch {
                    if (urlUpdateApk.isNotEmpty()) {
                        useCase.downloadAndInstallUpdateDevice(urlUpdateApk).collect {
                            if (it > 0f && it < 1f) {
                                _eventUpdateState.send(
                                    UpdateProgressAppState(
                                        progress = it,
                                        message = "Sedang Mengunduh Aplikasi, Harap tunggu!"
                                    )
                                )
                            } else {
                                _eventUpdateState.send(
                                    FinishedUpdate(
                                        message = "Berhasil Mengunduh Aplikasi!"
                                    )
                                )
                            }
                        }
                    } else {
                        _eventUpdateState.send(
                            FailedUpdate(
                                message = "Url Update Tidak Ditemukan"
                            )
                        )
                        Log.e(TAG, "UpdateApplication: url is empty")
                    }
                }
            }

            // not refresh content template || just get template info
            HomeEvent.RefreshTemplate -> {
                getTemplateInfo()
            }

            is HomeEvent.InsertMediaItemToEntity -> {
                viewModelScope.launch {
                    val mediaAnalyticsItem = mediaAnalyticsUseCase.getMediaAnalyticsByFilename(
                        event.mediaItem.filename
                    ).firstOrNull()

                    val deviceId = dataStore.idDevice.firstOrNull()

                    mediaAnalyticsItem?.let { mediaItem ->
                        deviceId?.let { deviceId ->
                            Log.d(TAG, "InsertMediaItemToEntity: Update existing media item")
                            mediaAnalyticsUseCase.insertMediaAnalyticsToLocal(
                                event.mediaItem.copy(
                                    deviceId = deviceId.trim().toInt(),
                                    impression = mediaItem.impression + 1,
                                )
                            )
                        }
                    } ?: run {
                        deviceId?.let { deviceId ->
                            Log.d(TAG, "InsertMediaItemToEntity: Insert new media item")
                            mediaAnalyticsUseCase.insertMediaAnalyticsToLocal(
                                event.mediaItem.copy(
                                    deviceId = deviceId.trim().toInt(),
                                    impression = 1
                                )
                            )
                        }
                    }
                }
            }

            HomeEvent.OnSearchClicked -> {
                getSearchTemplate(
                    searchQuery = _homeState.value.searchQuery
                )
            }

            is HomeEvent.OnSearchQueryChange -> {
                _homeState.update { state ->
                    state.copy(
                        searchQuery = event.query
                    )
                }
            }

            is HomeEvent.OnPickTemplateResult -> {
                viewModelScope.launch {
                    Log.d(TAG, "onPickTemplateResult: ${event.templateId}")
                    pickTemplateFromServer(event.templateId)
                }
            }

            HomeEvent.OnGetListFileFromUSB -> {
                viewModelScope.launch {
                    _homeState.update {
                        it.copy(
                            isLoading = true
                        )
                    }

                    val listFileFromUsb = usbHelper
                        .getFilesFromUsbDevice()
                        .filter { usbFile ->
                            usbFile.name.endsWith(STHX_EXT, ignoreCase = true)
                        }

                    Log.i(TAG, "OnGetListFileFromUSB: $listFileFromUsb")
                    _homeState.update {
                        it.copy(
                            sthxFiles = listFileFromUsb,
                            isLoading = false
                        )
                    }
                }
            }

            is HomeEvent.OnActionCopyFileToExternalStorage -> {
                viewModelScope.launch {
                    _homeState.update {
                        it.copy(
                            isLoading = true
                        )
                    }

                    copyFileToInternalStorage(event.usbFile)
                }
            }

            is HomeEvent.OnRequestRssFromXmlWebsite -> {
                val url = event.url
                viewModelScope.launch {
                    try {
                        val dto = useCase.getRssTemplate(url)
                        Log.i(TAG, "RSS Template XML: $dto")
                        _state
                            .update {
                                it.copy(
                                    rssFeedTemplate = dto
                                )
                            }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    private suspend fun copyFileToInternalStorage(usbFile: UsbFile) {
        try {
            val destDir = File(FileUtils.dirSentuhOsFolder)

            // Ensure the destination directory exists
            if (!destDir.exists()) {
                destDir.mkdirs()
            }

            // Create destination file with the USB file's name
            val dest = File(destDir, /*usbFile.name*/"publish.zip")

            // If a directory with the same name exists, delete it
            if (dest.exists() && dest.isDirectory) {
                dest.deleteRecursively()
            }

            val result = usbHelper.copyFileToFile(
                usbFile,
                dest
            )

            if (result) {
                val pathUnzip = File(FileUtils.dirSentuhOsFolder)
                if (!pathUnzip.exists()) {
                    pathUnzip.mkdirs()
                }

                val success = unZip(dest.absolutePath, pathUnzip.absolutePath)

                if (success) {
                    Log.v(TAG, "unzip: success")
                } else {
                    Log.e(TAG, "unzip: failed")
                }

                val contentFromDB = useCase
                    .getDownloadContentMediaFromLocal(dataStore.idDevice.first())
                    .firstOrNull()

                mapDataFromStorageToDB(contentFromDB)

                Toast.makeText(
                    context,
                    "Berhasil menyalin file ${usbFile.name} ke ${dest.absolutePath}",
                    Toast.LENGTH_LONG
                ).show()

            } else {
                Toast.makeText(
                    context,
                    "Gagal menyalin file ${usbFile.name}",
                    Toast.LENGTH_LONG
                ).show()
            }

            _homeState.update {
                it.copy(
                    isLoading = false
                )
            }
        } catch (e: Exception) {
            _homeState.update {
                it.copy(
                    isLoading = false
                )
            }

            Log.e(TAG, "Error copying file: ${e.message}", e)
            Toast.makeText(
                context,
                "Error menyalin file: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private suspend fun mapDataFromStorageToDB(
        data: DownloadContentDomain?
    ) = supervisorScope {
        Log.d(TAG, "mapContentFromStorageToDB: execute mapping from storage!")

        val configDto = try {
            val configFile = File(FileUtils.dirConfig, "config.txt")
            val jsonString = configFile.readText()
            jsonOption.decodeFromString<ConfigDto>(jsonString)
        } catch (e: SerializationException) {
            e.printStackTrace()
            Log.e(TAG, "mapDataFromStorageToDB: Failed parsing files to Domain")
            return@supervisorScope
        }

        launch(Dispatchers.IO) {
            mapConfigToDB(configDto)
        }

        launch(Dispatchers.IO) {
            mapContentToDB(data, configDto)
        }
    }

    private suspend fun mapConfigToDB(
        configDto: ConfigDto
    ) {
        Log.d(TAG, "mapConfigToDB: execute mapping config to db!")

        dataStore.setTemplateId(configDto.id.toString())
        dataStore.setUrlHostSignage(configDto.server.toString())
    }

    private suspend fun mapContentToDB(
        data: DownloadContentDomain?,
        configDto: ConfigDto
    ) {
        Log.d(TAG, "mapContentToDB: execute mapping content to db!")
        val mutableFileList = mutableListOf<File>()

        val files = File(FileUtils.dirViews)

        if (!files.exists()) {
            Log.e(TAG, "mapContentToDB: ${files.name} is not exists")
            return
        }

        files.listFiles()
            ?.filter { file ->
                file.name.startsWith("view")
            }
            ?.fastForEach { file ->
                mutableFileList.add(file)
            }

        if (mutableFileList.isEmpty()) {
            Log.e(TAG, "mapContentToDB: ${files.name} is empty")
            return
        }

        val mapFilesToDomain = mutableFileList.mapNotNull { file ->
            val jsonString = file.readText()
            try {
                val viewsDto = jsonOption.decodeFromString<ViewsDto>(jsonString)
                viewsDto.toDomain()
            } catch (e: SerializationException) {
                e.printStackTrace()
                Log.e(TAG, "mapContentToDB: Failed {${file.name}} files to Domain")
                null
            }
        }

        if (mapFilesToDomain.isEmpty()) {
            Log.e(TAG, "mapContentToDB: mapFilesToDomain is empty")
            return
        }

        val contentDataDomain = data?.copy(
            listLayout = mapFilesToDomain,
            contentTemplateId = configDto.id
        )

        contentDataDomain?.let {
            useCase.insertDownloadContentMediaToLocal(
                contentDataDomain,
                deviceId
            )
        }
    }

    private fun subscribeToChannelWS(wsUrl: String, idDevice: String) {
        if (wsUrl.isNotEmpty() && idDevice.isNotEmpty()) {
            val item = DataItemSubscribe(
                channel = "device-channel.$idDevice"
            )
            val subscribe = SubscribeToChannelModel(
                data = item,
                event = "pusher:subscribe"
            )

            val jsonOptions = Json {
                encodeDefaults = true
                prettyPrint = true
            }

            val json = jsonOptions.encodeToString(subscribe)
            Log.d(MainViewModel::class.simpleName, "json => $json ")

            listenWebsocket(wsUrl, subscribe)
        } else {
            Log.e("MainViewModel", "Subscribe to channel failed")
        }
    }

    private suspend fun validateToTriggerDownloadContent(
        version: Int?,
        idDevice: Int,
        mapping: CommandWebsocketData,
        isNewContent: Boolean,
        isCampaign: Boolean
    ) = supervisorScope {
        launch {
            if (version == null) {
                Log.e(TAG, "validateToTriggerDownloadContent: version is null")
                return@launch
            }

            //diskusikan lagi terhadap logic dibawah ini! sementara digunakan untuk proses debug
            if (!isNewContent) {
                Log.e(TAG, "validateToTriggerDownloadContent: isNewContent is false")
                return@launch
            }

            if (version != (commandWebsocketData?.data?.version ?: -1)) {
                if (!isCampaign) {
                    useCase.insertCommandWebSocketToLocal(mapping, idDevice)
                    FileUtils.saveConfigFromSocketToInternalStorage(mapping)
                    println("getDownloadContent sebelum Dipanggil")
                    getDownloadContent(
                        templateId = mapping.data?.templateId.toString(),
                    )
                }
            } else {
                Log.e(TAG, "validateToTriggerDownloadContent: version is same")
            }
        }

        launch(ioDispatcher) {
            if (isCampaign) {
                Log.d(TAG, "validateToTriggerDownloadContent: isCampaign is true")
                campaignUseCase
                    .getCampaignSchedule(
                        hostUrl = hostUrl,
                        deviceId = idDevice.toString(),
                        token = dataStore.token.first()
                    ).collectLatest { result ->
                        result
                            .onSuccess { campaignSchedule ->
                                dataStore.setIsCampaign(isCampaign)
                                Log.d(TAG, "Campaign Schedule: $campaignSchedule")
                                campaignSchedule?.let {
                                    FileUtils.saveCampaignScheduleToInternalStorage(
                                        it,
                                        ioDispatcher
                                    )
                                }
                                campaignUseCase.deleteAllCampaignContent()
                                campaignSchedule?.campaigns?.forEach { campaign ->
                                    getDownloadContent(
                                        templateId = campaign.templateId.toString(),
                                        isCampaign = isCampaign,
                                        campaignId = campaign.id.toString()
                                    )
                                }
                            }
                            .onFailure { _, msg, _ ->
                                Log.e(TAG, "Error getting campaign schedule: $msg")
                            }
                    }
            }
        }
    }

    private suspend fun getDownloadContent(
        templateId: String,
        fromChangeTemplate: Boolean = false,
        isCampaign: Boolean = false,
        campaignId: String = "0"
    ) {
        if (hostUrl.isNotEmpty()) {
            Log.d("MainViewModel", "getDownloadContent: $hostUrl")
            useCase.getDownloadContentMedia(
                hostUrl = hostUrl,
                idContent = templateId,
                idDevice = deviceId,
                fromChangeTemplate = fromChangeTemplate,
                isCampaign = isCampaign
            ).collect { result ->
                result
                    .onSuccess { dataContent ->
                        downloadContentWithFiltering(
                            dataContent,
                            isCampaign,
                            campaignId
                        )
                    }
                    .onFailure { _, msg, _ ->
                        Log.e("MainViewModel", "Error getDownloadContent: $msg")
                    }
            }
            println("getDownloadContent Setelah Dipanggil")
        }
    }

    private suspend fun downloadContentWithFiltering(
        dataContent: DownloadContentDomain?,
        isCampaign: Boolean,
        campaignId: String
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
                    isCampaign = isCampaign,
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
                                resource.resource.substringBeforeLast(".") + ".json"
                            } else resource.resource,
                            context = context,
                            isCampaign = isCampaign,
                            onFinish = {
                                println("Download selesai: $it")
                            }
                        )
                        listResource.add(
                            DataResource(
                                name = if (resource.resource.endsWith(".website")) {
                                    resource.resource.substringBeforeLast(".") + ".json"
                                } else resource.resource,
                                urlResource = resource.urlResource
                            )
                        )
                    }
                }
            }
        }

        dataContent?.let { dataContent ->
            if (isCampaign) {
                campaignUseCase.insertCampaignContentToEntity(
                    dataContent,
                    deviceId,
                    campaignId
                )
                FileUtils.insertContentViewerCampaignToInternalStorage(dataContent)
            } else {
                useCase.insertDownloadContentMediaToLocal(dataContent, deviceId)
                FileUtils.insertDownloadContentResponseToInternalStorage(dataContent)
            }
        }

        val mapping = if (isCampaign) {
            File(FileUtils.dirResourceCampaign)
        } else {
            File(FileUtils.dirResource)
        }
        Log.d(TAG, "downloadContentWithFiltering: mapping dir => ${mapping.absolutePath}")

        val listFileResourceStorage = mapping.listFiles()?.map { it.name }
        Log.e("MainViewModel", "listFileResourceStorage: $listFileResourceStorage")

        if (!isCampaign) {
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
        }

        println("Loading berakhir ....")
        isLoadingApp = false
        _eventUpdateState.send(UpdateAppEvent.FinishedDownloadContent)
    }

    private fun listenWebsocket(
        wsUrl: String,
        subscribe: SubscribeToChannelModel
    ) = viewModelScope.launch(Dispatchers.Main) {
        useCase.connectForContentDSignageWebSockets(wsUrl, subscribe).collect {
            println("Listen socket => $it")
            val dataItem = it.data?.let { data -> jsonOption.decodeFromString<DataWebSocket>(data) }
            val mappingWsDomain = it.toDomain(dataItem = dataItem)
            Log.d("MainViewModel", "Mapping listenSocket -> $mappingWsDomain")

            launch {
                val event = mappingWsDomain.event
                val version = mappingWsDomain.data?.version
                val deviceIdValue = dataItem?.deviceId ?: deviceId.toIntOrNull() ?: 0

                if (event !in setOf(MESSAGE_CONNECTION_SUCCESS, MESSAGE_SUCCESS_SUBSCRIBE)) {
                    validateToTriggerDownloadContent(
                        version = version,
                        idDevice = deviceIdValue,
                        mapping = mappingWsDomain,
                        isNewContent = mappingWsDomain.data?.isNewContent ?: false,
                        isCampaign = mappingWsDomain.data?.isCampaign ?: false
                    )
                }
            }

            launch {
                mappingWsDomain.data?.templateId?.let { idContent ->
                    dataStore.setTemplateId(idContent.toString())
                    Log.d(TAG, "setTemplateId to Datastore -> $idContent")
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

    private fun getTemplateInfo() = viewModelScope.launch(ioDispatcher) {
        useCase.getTemplateInfo(
            hostUrl = hostUrl,
            templateId = dataStore
                .templateId
                .firstOrNull()
                ?.trim()
                ?.toIntOrNull() ?: (commandWebsocketData?.data?.templateId ?: 0)
        ).collectLatest { result ->
            result
                .onLoading {
                    Log.d(TAG, "getTemplateInfo: Loading")
                }
                .onSuccess { templateInfo ->
                    Log.d(TAG, "getTemplateInfo: Success $templateInfo")
                    _homeState.update { state ->
                        state.copy(
                            template = templateInfo?.template ?: state.template,
                        )
                    }
                }
                .onFailure { _, msg, _ ->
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
                    _homeState.update { state ->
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
                _homeState.update { state ->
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


    private suspend fun getAllTemplate() = withContext(ioDispatcher) {
        useCase.getSearchTemplate(
            hostUrl = hostUrl,
            searchQuery = "",
            token = dataStore.token.firstOrNull() ?: ""
        ).collectLatest { result ->
            result
                .onSuccess { templateList ->
                    Log.d(TAG, "getSearchTemplate: Success $templateList")
                    _homeState.update { state ->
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

    private suspend fun playCampaignSchedulerOrNot(
        ioDispatcher: CoroutineDispatcher
    ) = withContext(ioDispatcher) {
        combine(
            timeNowFromServer,
            campaignUseCase.getListCampaignScheduleFromDB().distinctUntilChanged(),
            dataStore.isCampaign.distinctUntilChanged()
        ) { timeNow, campaigns, isCampaign ->
            Log.d(TAG, "Current Time from Server: $timeNow")
            launch {
                if (isCampaign && campaigns.isNotEmpty()) {
                    Log.d(TAG, "Campaign is true!")
                    campaigns.fastForEachIndexed { idx, campaignSchedule ->
                        val dateStart = campaignSchedule.dateStart
                        val dateEnd = campaignSchedule.dateEnd
                        val timeStart = campaignSchedule.timeStart
                        val timeEnd = campaignSchedule.timeEnd

                        val scheduleStart = AppUtils.parseDateTime("$dateStart $timeStart")
                        val scheduleEnd = AppUtils.parseDateTime("$dateEnd $timeEnd")

                        val dateScheduleStart = scheduleStart.toLocalDate()
                        val dateScheduleEnd = scheduleEnd.toLocalDate()
                        val timeScheduleStart = scheduleStart.toLocalTime()
                        val timeScheduleEnd = scheduleEnd.toLocalTime()

                        Log.d(TAG, "Campaign Schedule index $idx: $campaignSchedule")

                        val isActiveCampaign = timeNow.toLocalDate() in dateScheduleStart..dateScheduleEnd &&
                                timeNow.toLocalTime() in timeScheduleStart..timeScheduleEnd

                        if (isActiveCampaign) {
                            Log.d(TAG, "Campaign is active: $campaignSchedule")
                            val currentContent = state.value.contentState

                            val contentShouldDisplay = campaignUseCase.getCampaignContent(
                                campaignSchedule.id.toString()
                            ).firstOrNull() ?: DownloadContentDomain()

                            if (currentContent != contentShouldDisplay) {
                                withContext(Dispatchers.Main) {
                                    Log.d(TAG, "isActiveCampaign => Update UI")
                                    _state.update {
                                        it.copy(
                                            contentState = contentShouldDisplay,
                                            isActiveCampaign = true
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val isShowRegularContent = campaigns.all { schedule ->
                        val dateStart = schedule.dateStart
                        val dateEnd = schedule.dateEnd
                        val timeStart = schedule.timeStart
                        val timeEnd = schedule.timeEnd

                        val dateScheduleStart = AppUtils.parseDate(dateStart.toString())
                        val dateScheduleEnd = AppUtils.parseDate(dateEnd.toString())
                        val timeScheduleStart = AppUtils.parseTime(timeStart.toString())
                        val timeScheduleEnd = AppUtils.parseTime(timeEnd.toString())

                        val dateNow = timeNow.toLocalDate()
                        val timeNow = timeNow.toLocalTime()

                        val datePlayCampaignContent =
                            (dateNow.isAfter(dateScheduleStart) || dateNow.isEqual(dateScheduleStart)) &&
                                    (dateNow.isBefore(dateScheduleEnd) || dateNow.isEqual(dateScheduleEnd))

                        val timePlayContentRegular = timeNow.isBefore(timeScheduleStart) ||
                                timeNow.isAfter(timeScheduleEnd)

                        Log.d(TAG, "timeNow.isBefore(timeScheduleStart): ${timeNow.isBefore(timeScheduleStart)}")
                        Log.d(TAG, "timeNow.isAfter(timeScheduleEnd): ${timeNow.isAfter(timeScheduleEnd)}")

                        Log.d(TAG, "datePlayCampaignContent: $datePlayCampaignContent")
                        Log.d(TAG, "timePlayContentRegular: $timePlayContentRegular")

                        if (datePlayCampaignContent) {
                            timePlayContentRegular
                        } else {
                            true
                        }
                    }

                    if (isShowRegularContent) {
                        Log.d(TAG, "Campaign is not active play!")
                        val currentContent = state.value.contentState

                        val deviceId = dataStore.idDevice.first()
                        val contentShouldDisplay = useCase.getDownloadContentMediaFromLocal(
                            deviceId
                        ).firstOrNull() ?: DownloadContentDomain()

                        if (currentContent != contentShouldDisplay) {
                            withContext(Dispatchers.Main) {
                                Log.d(TAG, "isShowRegularContent => Update UI")
                                _state.update {
                                    it.copy(
                                        contentState = contentShouldDisplay,
                                        isActiveCampaign = false
                                    )
                                }
                            }
                        }
                    }

                    val shouldRemoveCampaignSchedule = campaigns.all { campaignSchedule ->
                        val dateEnd = campaignSchedule.dateEnd
                        val timeEnd = campaignSchedule.timeEnd

                        val dateNow = timeNow.toLocalDate()
                        val timeNow = timeNow.toLocalTime()

                        val dateEndSchedule = AppUtils.parseDate(dateEnd.orEmpty())
                        val timeEndSchedule = AppUtils.parseTime(timeEnd.orEmpty())

                        dateNow.isAfter(dateEndSchedule) &&
                                timeNow.isAfter(timeEndSchedule)
                    }

                    if (shouldRemoveCampaignSchedule) {
                        Log.d(TAG, "shouldRemoveCampaignSchedule => Remove all campaign ")
                        campaignUseCase.deleteAllCampaignContent()
                        campaignUseCase.deleteAllCampaignSchedule()
                        dataStore.setIsCampaign(false)
                        withContext(Dispatchers.Main) {
                            _state.update {
                                it.copy(
                                    isActiveCampaign = false
                                )
                            }
                        }
                        FileUtils.deleteAllResourceCampaignInternalStorage()
                    }
                }
            }
        }.collect()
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
                this.deviceId = idDevice
                useCase.getDataWebSocketFromLocal(this.deviceId)
                    .collectLatest {
                        commandWebsocketData = it
                        Log.d(TAG, "webSocketDomainFromLocal: $commandWebsocketData")
                    }
            }
        }.flowOn(ioDispatcher)
            .launchIn(viewModelScope)
    }

    init {
        viewModelScope.launch {
            supervisorScope {
                launch {
                    FileUtils.initInternalStorageSentuhFolder(ioDispatcher)
                }

                launch {
                    dataStore.idDevice.collectLatest { idDevice ->
                        useCase.getDownloadContentMediaFromLocal(idDevice).collect { result ->
                            result?.let { data ->
                                _state.update { state ->
                                    state.copy(
                                        contentState = data
                                    )
                                }
                            }
                            Log.d(TAG, "contentMediaData: ${_state.value.contentState}")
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

    init {
        viewModelScope.launch {
            supervisorScope {
                launch(ioDispatcher) {
                    if (dataStore.urlHostSignage.first().isNotBlank() &&
                        dataStore.idDevice.first().isNotBlank()
                    ) {
                        useCase.getTimeServer(
                            hostUrl = dataStore.urlHostSignage.first(),
                            deviceId = dataStore.idDevice.first()
                        ).collectLatest { result ->
                            result
                                .onSuccess { timeServer ->
                                    Log.d(TAG, "Time Server: $timeServer")
                                    val dateTime = "${timeServer?.date} ${timeServer?.time}"
                                    _timeNowFromServer.update { AppUtils.parseDateTime(dateTime) }
                                }
                                .onFailure { _, msg, _ ->
                                    withContext(Dispatchers.Main) {
                                        Log.e(TAG, "Error getting time server: $msg")
                                        Toast.makeText(
                                            context,
                                            "Error getting time server: $msg",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                        }
                    }
                }

                launch(ioDispatcher) {
                    while (isActive) {
                        delay(1.minutes + 2.seconds)
                        _timeNowFromServer.update {
                            it.plusMinutes(1)
                        }
                        Log.d(TAG, "Time Now Updated + 1 minutes")
                    }
                }

                launch {
                    playCampaignSchedulerOrNot(ioDispatcher)
                }
            }
        }
    }

    companion object {
        private const val MESSAGE_SUCCESS_SUBSCRIBE = "pusher_internal:subscription_succeeded"
        private const val MESSAGE_CONNECTION_SUCCESS = "pusher:connection_established"
        private const val TAG = "MainViewModel"
        private const val STHX_EXT = ".sthx"
    }
}