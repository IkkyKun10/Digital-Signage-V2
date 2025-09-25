package com.sentuh.dsv2.data.repository

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Environment
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.room.withTransaction
import com.ketch.Ketch
import com.ketch.Status
import com.sentuh.dsv2.BuildConfig
import com.sentuh.dsv2.data.local.db.DSignageDb
import com.sentuh.dsv2.data.remote.api.ApiClient
import com.sentuh.dsv2.data.remote.api.XmlParser
import com.sentuh.dsv2.data.remote.model.CampaignResultDto
import com.sentuh.dsv2.data.remote.model.DownloadContentDto
import com.sentuh.dsv2.data.remote.model.ErrorResponse
import com.sentuh.dsv2.data.remote.model.LoginDto
import com.sentuh.dsv2.data.remote.model.MessageDto
import com.sentuh.dsv2.data.remote.model.RegisterDto
import com.sentuh.dsv2.data.remote.model.TemplateInfoDto
import com.sentuh.dsv2.data.remote.model.TemplateResultDto
import com.sentuh.dsv2.data.remote.model.TemplateVersionDto
import com.sentuh.dsv2.data.remote.model.TimeServerDto
import com.sentuh.dsv2.data.remote.model.WebSocketDto
import com.sentuh.dsv2.data.remote.payload.LoginPayload
import com.sentuh.dsv2.data.remote.payload.MediaAnalyticItem
import com.sentuh.dsv2.data.remote.payload.MediaParamsPayload
import com.sentuh.dsv2.data.remote.payload.RegisterPayload
import com.sentuh.dsv2.data.remote.pusher.AndroidPusherConnectSource
import com.sentuh.dsv2.data.remote.ws.WebSocketDataSource
import com.sentuh.dsv2.data.utils.ErrorType
import com.sentuh.dsv2.data.utils.FileUtils
import com.sentuh.dsv2.data.utils.Resource
import com.sentuh.dsv2.data.utils.jsonOption
import com.sentuh.dsv2.domain.model.CampaignResultDomain
import com.sentuh.dsv2.domain.model.CampaignScheduleDomain
import com.sentuh.dsv2.domain.model.CommandWebsocketData
import com.sentuh.dsv2.domain.model.DownloadContentDomain
import com.sentuh.dsv2.domain.model.FaceDetection
import com.sentuh.dsv2.domain.model.LoginDomain
import com.sentuh.dsv2.domain.model.MediaAnalyticItemDomain
import com.sentuh.dsv2.domain.model.MessageDomain
import com.sentuh.dsv2.domain.model.RegisterDomain
import com.sentuh.dsv2.domain.model.RssFeed
import com.sentuh.dsv2.domain.model.SubscribeToChannelModel
import com.sentuh.dsv2.domain.model.TemplateInfoDomain
import com.sentuh.dsv2.domain.model.TemplateResultDomain
import com.sentuh.dsv2.domain.model.TemplateVersionDomain
import com.sentuh.dsv2.domain.model.TimeServerDomain
import com.sentuh.dsv2.domain.repository.DSignageRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import io.ktor.client.call.body
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.utils.io.errors.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import java.io.File
import javax.inject.Inject
import kotlin.coroutines.coroutineContext

/**
 * @author riezky maisyar
 */

class DSignageRepositoryImpl @Inject constructor(
    private val apiClient: ApiClient,
    private val webSocketDataSource: WebSocketDataSource,
    private val pusher: AndroidPusherConnectSource,
    private val db: DSignageDb,
    private val xmlParser: XmlParser,
    private val ketch: Ketch,
    @ApplicationContext private val context: Context
) : DSignageRepository {
    override fun login(
        hostUrl: String,
        username: String,
        password: String
    ): Flow<Resource<LoginDomain, ErrorResponse>> {
        return flow {
            emit(Resource.Loading())

            val loginPayload = LoginPayload(username, password)

            val response: LoginDto = try {
                apiClient.login(hostUrl, loginPayload).body<LoginDto>()
            } catch (e: ClientRequestException) {
                emit(
                    Resource.Error(
                        ErrorType.CLIENT_EXCEPTION,
                        e.response.body<ErrorResponse>().message ?: e.message,
                        null
                    )
                )
                e.printStackTrace()
                return@flow
            } catch (e: ServerResponseException) {
                emit(
                    Resource.Error(
                        ErrorType.SERVER_EXCEPTION,
                        e.response.body<ErrorResponse>().message ?: e.message,
                        null
                    )
                )
                e.printStackTrace()
                return@flow
            } catch (e: HttpRequestTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SocketTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: IOException) {
                emit(Resource.Error(ErrorType.IO_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SerializationException) {
                emit(Resource.Error(ErrorType.SERIALIZATION_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: ResponseException) {
                emit(Resource.Error(ErrorType.HTTP_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: Exception) {
                emit(Resource.Error(ErrorType.UNKNOWN_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            }

            val domain = response.toEntity().toDomain()
            emit(Resource.Success(domain))
        }
    }

    override fun registerDevice(
        hostUrl: String,
        registerPayload: RegisterPayload,
        token: String
    ): Flow<Resource<RegisterDomain, ErrorResponse>> {
        return flow {
            emit(Resource.Loading())

            val response: RegisterDto = try {
                apiClient.registerDevice(registerPayload, hostUrl, token).body<RegisterDto>()
            } catch (e: ClientRequestException) {
                emit(
                    Resource.Error(
                        ErrorType.CLIENT_EXCEPTION,
                        e.response.body<ErrorResponse>().message ?: e.message,
                        null
                    )
                )
                e.printStackTrace()
                return@flow
            } catch (e: ServerResponseException) {
                emit(
                    Resource.Error(
                        ErrorType.SERVER_EXCEPTION,
                        e.response.body<ErrorResponse>().message ?: e.message,
                        null
                    )
                )
                e.printStackTrace()
                return@flow
            } catch (e: HttpRequestTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SocketTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: IOException) {
                emit(Resource.Error(ErrorType.IO_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SerializationException) {
                emit(Resource.Error(ErrorType.SERIALIZATION_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: ResponseException) {
                emit(Resource.Error(ErrorType.HTTP_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: Exception) {
                emit(Resource.Error(ErrorType.UNKNOWN_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            }

            val domain = response.toRegisterEntity().toRegisterDomain()
            emit(Resource.Success(domain))
        }
    }

    override fun getDownloadContentMedia(
        hostUrl: String,
        idContent: String,
        idDevice: String,
        fromChangeTemplate: Boolean,
        isCampaign: Boolean
    ): Flow<Resource<DownloadContentDomain, ErrorResponse>> {
        return flow {
            emit(Resource.Loading())

            val response: DownloadContentDto = try {
                apiClient.getContentMedia(
                    hostUrl = hostUrl,
                    templateId = idContent,
                    deviceId = idDevice,
                    fromChangeTemplate = fromChangeTemplate,
                    isCampaign = isCampaign
                ).body<DownloadContentDto>()
            } catch (e: ClientRequestException) {
                emit(
                    Resource.Error(
                        ErrorType.CLIENT_EXCEPTION,
                        e.response.body<ErrorResponse>().message ?: e.message,
                        null
                    )
                )
                e.printStackTrace()
                return@flow
            } catch (e: ServerResponseException) {
                emit(
                    Resource.Error(
                        ErrorType.SERVER_EXCEPTION,
                        e.response.body<ErrorResponse>().message ?: e.message,
                        null
                    )
                )
                e.printStackTrace()
                return@flow
            } catch (e: HttpRequestTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SocketTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: IOException) {
                emit(Resource.Error(ErrorType.IO_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SerializationException) {
                emit(Resource.Error(ErrorType.SERIALIZATION_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: ResponseException) {
                emit(Resource.Error(ErrorType.HTTP_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: Exception) {
                emit(Resource.Error(ErrorType.UNKNOWN_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            }

            val entity = response.toEntity(idDevice)
            val domain = entity.toDomain()
            emit(Resource.Success(domain))
        }
    }

    override suspend fun insertDownloadContentMediaToLocal(
        downloadContentDomain: DownloadContentDomain,
        idDevice: String
    ) {
        try {
            db.withTransaction {
                db.dao.upsertDownloadContent(downloadContentDomain.toEntity(idDevice))
                Log.d(TAG, "insertDownloadContentMediaToLocal to DB: Success!")
            }
        } catch (e: java.io.IOException) {
            e.printStackTrace()
            Log.e(TAG, "insertDownloadContentMediaToLocal: Failed")
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e(TAG, "insertDownloadContentMediaToLocal: Failed")
        }
    }

    override fun getDownloadContentMediaFromLocal(idDevice: String): Flow<DownloadContentDomain?> {
        return db.dao.getDownloadContent(idDevice).map { it?.toDomain() }
    }

    override suspend fun initWebSocket(wsUrl: String) {
        webSocketDataSource.initWebSocket(wsUrl)
    }

    override fun connectForContentDSignageWebSockets(
        wsUrl: String,
        subscribe: SubscribeToChannelModel
    ): Flow<WebSocketDto> {
        /*webSocketDataSource.connectForContentDSignageWebSockets(wsUrl, subscribe)*/
        return webSocketDataSource.listenSocketWithReConnection(wsUrl, subscribe)
    }

    override fun getPusherFromServer(idDevice: String): Flow<String> {
        return pusher.getDataFromServer(idDevice)
    }

    override suspend fun subscribeToChannel(data: SubscribeToChannelModel) {
//        webSocketDataSource.subscribeToChannel(data)
    }

    override suspend fun insertCommandWebSocketToLocal(data: CommandWebsocketData, idDevice: Int) {
        try {
            val entity = data.toEntity(idDevice)
            db.dao.upsertWebSocketEvent(entity)
            Log.d(TAG, "insertWebSocketEvent to DB: Success!")
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e(TAG, "insertWebSocketEvent to DB: Failed")
        }
    }

    override fun getWebSocketDataFromLocal(idDevice: String): Flow<CommandWebsocketData?> {
        return db.dao.getWebSocketEvent(idDevice).map { it?.toDomain() }
    }

    override suspend fun saveConfigRegisterToLocal(registerDomain: RegisterDomain) {
        try {
            db.dao.upsertRegister(registerDomain.toEntity())
            Log.d(TAG, "saveConfigRegisterToLocal to DB: Success!")
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e(TAG, "saveConfigRegisterToLocal: Failed")
        }
    }

    override suspend fun downloadFileContent(
        urlDownload: String,
        nameFile: String,
        context: Context,
        isCampaign: Boolean,
        onFinish: (filePath: String) -> Unit
    ) {
        if (nameFile.endsWith(".rss")) {
            val id = xmlParser.downloadRssFile(urlDownload, nameFile, isCampaign)
            val result = ketch.observeDownloadById(id)
                .filter { it?.status == Status.SUCCESS }
                .firstOrNull()
            if (result != null) {
                onFinish(
                    "path: ${result.path}\nfilename: ${result.fileName}"
                )
            }
        } else {
            val directoryResource = if (isCampaign) {
                File(FileUtils.dirResourceCampaign)
            } else {
                File(FileUtils.dirResource)
            }
            val filesResource = directoryResource.listFiles()?.map { it.name }
            if (filesResource?.contains(nameFile)?.not() == true) {
                apiClient.downloadFileContent(
                    urlDownload = urlDownload,
                    nameFile = nameFile,
                    context = context,
                    isCampaign = isCampaign,
                    onFinish = onFinish
                )
            } else {
                Log.e(TAG, "downloadFileContent: $nameFile File content is available, Download ignore...!")
            }
        }
    }

    override suspend fun closeWebSocket() {
        webSocketDataSource.close()
    }

    override fun downloadAndInstallUpdateDevice(url: String): Flow<Float> {
        return channelFlow {
            val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val fileName = FILENAME_UPDATE
//        val destination = "${Environment.DIRECTORY_DOWNLOADS}/$fileName"

            // Jika file sudah ada, hapus terlebih dahulu
            val file = File(FileUtils.dirUpdate, fileName)
            if (file.exists()) {
                file.delete()
            }

            // Mengatur DownloadManager untuk mengunduh file APK
            val request = DownloadManager.Request(
                url.toUri()
            ).apply {
                setMimeType("application/vnd.android.package-archive")
                setTitle("Mengunduh Pembaruan")
                setDescription("Harap tunggu hingga unduhan selesai.")
                setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    "NewSentuhOS/Update/$fileName"
                )
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            }
            Log.e(TAG, "downloadAndInstallApk: Download Progress")

            val downloadId = downloadManager.enqueue(request)

            // Mendaftarkan BroadcastReceiver untuk memproses instalasi setelah unduhan selesai
            val onComplete = object : BroadcastReceiver() {
                override fun onReceive(ctxt: Context, intent: Intent) {
                    val uri = downloadManager.getUriForDownloadedFile(downloadId)
                    if (uri != null) {
                        println("uri download apk: $uri")
                        Toast.makeText(context, "Download Finished", Toast.LENGTH_SHORT).show()
                        installApk()
                        Log.e(TAG, "downloadAndInstallApk: Download Finished")
                    } else {
                        Toast.makeText(context, "Gagal mengunduh pembaruan", Toast.LENGTH_SHORT).show()
                    }
                    context.unregisterReceiver(this)
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(
                    onComplete,
                    IntentFilter(
                        DownloadManager.ACTION_DOWNLOAD_COMPLETE
                    ),
                    Context.RECEIVER_EXPORTED,
                )
            } else {
                @Suppress("UnspecifiedRegisterReceiverFlag")
                context.registerReceiver(
                    onComplete,
                    IntentFilter(
                        DownloadManager.ACTION_DOWNLOAD_COMPLETE
                    ),
                )
            }

            // Memantau progres pengunduhan dan mengirimkan nilai progres ke Flow
            var isDownloading = true
            while (isDownloading) {
                val query = DownloadManager.Query().setFilterById(downloadId)
                val cursor = downloadManager.query(query)
                if (cursor != null && cursor.moveToFirst()) {
                    // Mendapatkan status unduhan
                    val statusIndex = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                    val status = cursor.getInt(statusIndex)
                    // Mendapatkan jumlah byte yang telah diunduh dan total byte
                    val downloadedIndex = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                    val totalIndex = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                    val bytesDownloaded = cursor.getInt(downloadedIndex)
                    val totalBytes = cursor.getInt(totalIndex)

                    // Menghitung progres (jika totalBytes > 0)
                    val progress = if (totalBytes > 0) bytesDownloaded.toFloat() / totalBytes else 0f
                    try {
                        send(progress)
                    } catch (e: Exception) {
                        // Jika channel tertutup, hentikan loop
                        isDownloading = false
                        e.printStackTrace()
                    }

                    // Mengecek apakah unduhan telah selesai atau gagal
                    if (status == DownloadManager.STATUS_SUCCESSFUL || status == DownloadManager.STATUS_FAILED) {
                        // Pastikan progres akhir mencapai 100%
                        try {
                            send(1f)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                        isDownloading = false
                    }
                }
                cursor?.close()
                delay(1000L) // Delay selama 1 detik sebelum memeriksa lagi
            }
        }
    }

    private fun installApk() {
        // Menggunakan FileProvider jika dibutuhkan (untuk Android 7.0+)
        val apkFile = File(
            FileUtils.dirUpdate,
            FILENAME_UPDATE
        )

        if (!apkFile.exists()) {
            Toast.makeText(context, "File APK tidak ditemukan!", Toast.LENGTH_LONG).show()
            return
        }

        val apkUriForInstall = FileProvider.getUriForFile(
            context,
            "${BuildConfig.APPLICATION_ID}.fileprovider",
            apkFile
        )

        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
        }

        installIntent.setDataAndType(apkUriForInstall, "application/vnd.android.package-archive")
        installIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        installIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        installIntent.putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
        installIntent.data = apkUriForInstall

        try {
            Log.e(TAG, "installApk: Memanggil install apk")
            context.startActivity(installIntent)
            Log.e(TAG, "APK Path: ${apkFile.absolutePath}")
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Gagal membuka file untuk instalasi.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun getTemplateInfo(
        hostUrl: String,
        templateId: Int,
    ): Flow<Resource<TemplateInfoDomain, ErrorResponse>> {
        return flow {
            emit(Resource.Loading())

            val response: TemplateInfoDto = try {
                val responseHttp = apiClient.getTemplateInfo(hostUrl, templateId.toString())
                when (responseHttp.status.value) {
                    in 200..299 -> {
                        responseHttp.body<TemplateInfoDto>()
                    }

                    else -> {
                        emit(
                            Resource.Error(
                                ErrorType.HTTP_EXCEPTION,
                                responseHttp.body<ErrorResponse>().message ?: "Unknown error",
                                null
                            )
                        )
                        return@flow
                    }
                }
            } catch (e: HttpRequestTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SocketTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: kotlinx.io.IOException) {
                emit(Resource.Error(ErrorType.IO_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SerializationException) {
                emit(Resource.Error(ErrorType.SERIALIZATION_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: ResponseException) {
                emit(Resource.Error(ErrorType.HTTP_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: Exception) {
                coroutineContext.ensureActive()
                emit(Resource.Error(ErrorType.UNKNOWN_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            }

            val domain = response.toDomain()
            emit(Resource.Success(domain))
        }


    }

    override fun getTemplateVersion(
        hostUrl: String,
        deviceId: Int
    ): Flow<Resource<TemplateVersionDomain, ErrorResponse>> {
        return flow {
            emit(Resource.Loading())

            val response = try {
                val responseHttp = apiClient.checkVersionTemplateDevice(hostUrl, deviceId.toString())
                when (responseHttp.status.value) {
                    in 200..299 -> {
                        responseHttp.body<TemplateVersionDto>()
                    }

                    else -> {
                        emit(
                            Resource.Error(
                                ErrorType.HTTP_EXCEPTION,
                                responseHttp.body<ErrorResponse>().message ?: "Unknown error",
                                null
                            )
                        )
                        return@flow
                    }
                }
            } catch (e: HttpRequestTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SocketTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: kotlinx.io.IOException) {
                emit(Resource.Error(ErrorType.IO_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SerializationException) {
                emit(Resource.Error(ErrorType.SERIALIZATION_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: Exception) {
                coroutineContext.ensureActive()
                emit(Resource.Error(ErrorType.UNKNOWN_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            }

            val domain = response.toDomain()
            emit(Resource.Success(domain))
        }
    }

    override fun sendMediaAnalytics(
        hostUrl: String,
        payload: MediaParamsPayload,
        token: String
    ): Flow<Resource<MessageDomain, ErrorResponse>> {
        return flow {
            emit(Resource.Loading())

            val response = try {
                val responseHttp = apiClient.sendMediaAnalytics(hostUrl, payload, token)
                when (responseHttp.status.value) {
                    in 200..299 -> {
                        responseHttp.body<MessageDto>()
                    }

                    else -> {
                        emit(
                            Resource.Error(
                                statusCode = ErrorType.HTTP_EXCEPTION,
                                message = responseHttp.body<ErrorResponse>().message ?: "Unknown error",
                                data = null,
                                errorResponse = responseHttp.body<ErrorResponse>()
                            )
                        )
                        return@flow
                    }
                }
            } catch (e: HttpRequestTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SocketTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: kotlinx.io.IOException) {
                emit(Resource.Error(ErrorType.IO_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SerializationException) {
                emit(Resource.Error(ErrorType.SERIALIZATION_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: Exception) {
                coroutineContext.ensureActive()
                emit(Resource.Error(ErrorType.UNKNOWN_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            }

            val domain = response.toDomain()
            emit(Resource.Success(domain))
        }
    }

    override fun getCampaignSchedule(
        hostUrl: String,
        deviceId: String,
        token: String
    ): Flow<Resource<CampaignResultDomain, ErrorResponse>> {
        return flow {
            emit(Resource.Loading())

            val response = try {
                val responseHttp = apiClient.getCampaignSchedule(hostUrl, deviceId, token)
                when (responseHttp.status.value) {
                    in 200..299 -> {
                        responseHttp.body<CampaignResultDto>()
                    }

                    else -> {
                        emit(
                            Resource.Error(
                                ErrorType.HTTP_EXCEPTION,
                                responseHttp.body<ErrorResponse>().message ?: "Unknown error",
                                null
                            )
                        )
                        return@flow
                    }
                }
            } catch (e: HttpRequestTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SocketTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: kotlinx.io.IOException) {
                emit(Resource.Error(ErrorType.IO_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SerializationException) {
                emit(Resource.Error(ErrorType.SERIALIZATION_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: Exception) {
                coroutineContext.ensureActive()
                emit(Resource.Error(ErrorType.UNKNOWN_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            }

            try {
                withContext(Dispatchers.IO) {
                    db.withTransaction {
                        db.dao.deleteAllCampaignSchedule()
                        Log.d(TAG, "deleteAllCampaignSchedule to DB: Success!")
                        // Upsert campaigns to DB
                        response.campaigns?.map {
                            db.dao.upsertCampaignScheduleToEntity(it.toEntity())
                            Log.i(TAG, "upsertCampaignSchedule: Campaign ID (${it.id}) to DB: Success!")
                        }
                    }
                }
            } catch (e: kotlinx.io.IOException) {
                e.printStackTrace()
                Log.e(TAG, "Fail write and delete All Campaign: ${e.message}")
                emit(
                    Resource.Error(
                        ErrorType.IO_EXCEPTION,
                        e.message.toString(),
                        null
                    )
                )
                return@flow
            } catch (e: Exception) {
                e.printStackTrace()
                Log.e(TAG, "Fail write and delete All Campaign: ${e.message}")
                emit(
                    Resource.Error(
                        ErrorType.UNKNOWN_EXCEPTION,
                        e.message.toString(),
                        null
                    )
                )
                return@flow
            }

            val domain = response.toDomain()
            emit(Resource.Success(domain))
        }
    }

    override fun getSearchTemplate(
        hostUrl: String,
        query: String,
        token: String
    ): Flow<Resource<TemplateResultDomain, ErrorResponse>> {
        return flow {
            emit(Resource.Loading())

            val response = try {
                val responseHttp = apiClient.searchTemplate(hostUrl, token, query)
                when (responseHttp.status.value) {
                    in 200..299 -> {
                        responseHttp.body<TemplateResultDto>()
                    }

                    else -> {
                        emit(
                            Resource.Error(
                                ErrorType.HTTP_EXCEPTION,
                                responseHttp.body<ErrorResponse>().message ?: "Unknown error",
                                null
                            )
                        )
                        return@flow
                    }
                }
            } catch (e: HttpRequestTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SocketTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: kotlinx.io.IOException) {
                emit(Resource.Error(ErrorType.IO_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SerializationException) {
                emit(Resource.Error(ErrorType.SERIALIZATION_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: Exception) {
                coroutineContext.ensureActive()
                emit(Resource.Error(ErrorType.UNKNOWN_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            }

            val domain = response.toDomain()
            emit(Resource.Success(domain))
        }
    }

    override fun uploadCaptureScreen(
        hostUrl: String,
        file: File,
        token: String,
        deviceId: String
    ): Flow<Resource<MessageDomain, ErrorResponse>> {
        return flow {
            emit(Resource.Loading())

            val response = try {
                val responseHttp = apiClient.uploadCaptureScreen(hostUrl, deviceId, file, token)
                when (responseHttp.status.value) {
                    in 200..299 -> {
                        responseHttp.body<MessageDto>()
                    }

                    else -> {
                        emit(
                            Resource.Error(
                                ErrorType.HTTP_EXCEPTION,
                                responseHttp.body<ErrorResponse>().message ?: "Unknown error",
                                null
                            )
                        )
                        return@flow
                    }
                }
            } catch (e: HttpRequestTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SocketTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: kotlinx.io.IOException) {
                emit(Resource.Error(ErrorType.IO_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SerializationException) {
                emit(Resource.Error(ErrorType.SERIALIZATION_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: Exception) {
                coroutineContext.ensureActive()
                emit(Resource.Error(ErrorType.UNKNOWN_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            }

            val domain = response.toDomain()
            emit(Resource.Success(domain))
        }
    }

    override fun getMediaAnalyticsFromEntity(): Flow<List<MediaAnalyticItem>?> {
        return db.dao.getMediaAnalytics().map { list ->
            list.map { it.toPayload() }
        }
    }

    override suspend fun insertMediaAnalytics(mediaAnalytic: MediaAnalyticItemDomain): Boolean {
        val entity = mediaAnalytic.toEntity()
        return withContext(Dispatchers.IO) {
            try {
                db.withTransaction {
                    db.dao.upsertMediaAnalytics(entity)
                    Log.d(TAG, "insertMediaAnalytics to DB: Success!")
                    true
                }
            } catch (e: java.io.IOException) {
                e.printStackTrace()
                Log.e(TAG, "insertMediaAnalytics: Failed")
                false
            } catch (e: Exception) {
                e.printStackTrace()
                Log.e(TAG, "insertMediaAnalytics: Failed")
                false
            }
        }
    }

    override suspend fun deleteAllMediaAnalytics(): Boolean {
        return try {
            withContext(Dispatchers.IO) {
                db.withTransaction {
                    db.dao.deleteAllMediaAnalytics()
                    Log.d(TAG, "deleteAllMediaAnalytics to DB: Success!")
                    true
                }
            }
        } catch (e: java.io.IOException) {
            e.printStackTrace()
            Log.e(TAG, "deleteAllMediaAnalytics: Failed")
            false
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e(TAG, "deleteAllMediaAnalytics: Failed")
            false
        }
    }

    override fun getMediaAnalyticsByFilename(filename: String): Flow<MediaAnalyticItemDomain?> {
        return db.dao.getMediaAnalyticsByFilename(filename).map { it?.toDomain() }
    }

    override fun getCampaignScheduleListFromEntity(): Flow<List<CampaignScheduleDomain>> {
        return db.dao.getListCampaignSchedule().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun deleteAllCampaignSchedule(): Boolean {
        return try {
            withContext(Dispatchers.IO) {
                db.withTransaction {
                    db.dao.deleteAllCampaignSchedule()
                    Log.d(TAG, "deleteAllCampaignSchedule to DB: Success!")
                    true
                }
            }
        } catch (e: java.io.IOException) {
            e.printStackTrace()
            Log.e(TAG, "deleteAllCampaignSchedule: Failed")
            false
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e(TAG, "deleteAllCampaignSchedule: Failed")
            false
        }
    }

    override fun getTimeServer(hostUrl: String, deviceId: String): Flow<Resource<TimeServerDomain, ErrorResponse>> {
        return flow {
            emit(Resource.Loading())

            val response = try {
                val responseHttp = apiClient.getTimeServer(hostUrl, deviceId)
                when (responseHttp.status.value) {
                    in 200..299 -> {
                        responseHttp.body<TimeServerDto>()
                    }

                    else -> {
                        emit(
                            Resource.Error(
                                ErrorType.HTTP_EXCEPTION,
                                responseHttp.body<ErrorResponse>().message ?: "Unknown error",
                                null
                            )
                        )
                        return@flow
                    }
                }
            } catch (e: HttpRequestTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SocketTimeoutException) {
                emit(Resource.Error(ErrorType.TIMEOUT_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: kotlinx.io.IOException) {
                emit(Resource.Error(ErrorType.IO_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: SerializationException) {
                emit(Resource.Error(ErrorType.SERIALIZATION_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            } catch (e: Exception) {
                coroutineContext.ensureActive()
                emit(Resource.Error(ErrorType.UNKNOWN_EXCEPTION, e.message.toString(), null))
                e.printStackTrace()
                return@flow
            }

            val domain = response.toDomain()
            emit(Resource.Success(domain))
        }
    }

    override suspend fun insertCampaignContentToEntity(
        campaignContentDomain: DownloadContentDomain,
        deviceId: String,
        campaignId: String
    ): Boolean {
        return try {
            withContext(Dispatchers.IO) {
                db.withTransaction {
                    db.dao.upsertDownloadCampaignContent(
                        campaignContentDomain.toCampaignEntity(deviceId, campaignId)
                    )
                    Log.d(TAG, "insertCampaignContentToEntity to DB: Success!")
                    true
                }
            }
        } catch (e: kotlinx.io.IOException) {
            e.printStackTrace()
            Log.e(TAG, "insertCampaignContentToEntity: Failed")
            false
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e(TAG, "insertCampaignContentToEntity: Failed")
            false
        }
    }

    override fun getCampaignContentFromDB(campaignId: String): Flow<DownloadContentDomain?> {
        return db.dao.getCampaignContent(campaignId).map { it?.toDomain() }
    }

    override suspend fun deleteAllCampaignContentAtDB(): Boolean {
        return try {
            withContext(Dispatchers.IO) {
                db.withTransaction {
                    db.dao.deleteAllCampaignContentFromDB()
                    Log.d(TAG, "deleteCampaignContentAtDB to DB: Success!")
                    true
                }
            }
        } catch (e: kotlinx.io.IOException) {
            e.printStackTrace()
            Log.e(TAG, "deleteCampaignContentAtDB: Failed")
            false
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e(TAG, "deleteCampaignContentAtDB: Failed")
            false
        }
    }

    override suspend fun deleteCampaignContentAtDB(
        campaignId: String,
    ): Boolean {
        return try {
            withContext(Dispatchers.IO) {
                db.withTransaction {
                    db.dao.deleteCampaignContentAtDB(campaignId)
                    Log.d(TAG, "deleteCampaignContentAtDB with campaignId: $campaignId => Success!")
                    true
                }
            }
        } catch (e: kotlinx.io.IOException) {
            e.printStackTrace()
            Log.e(TAG, "deleteCampaignContentAtDB: Failed")
            false
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e(TAG, "deleteCampaignContentAtDB: Failed")
            false
        }
    }

    override suspend fun saveCurrentContentToInternalStorage(
        dataContent: FaceDetection,
        file: File
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val dto = dataContent.toSerializer()
            val jsonString = jsonOption.encodeToString(dto)
            file.writeText(jsonString)
            Log.d(TAG, "saveCurrentContentToInternalStorage: Success!, path: ${file.absolutePath}")
            true
        } catch (e: SerializationException) {
            e.printStackTrace()
            Log.e(TAG, "saveCurrentContentToInternalStorage: Failed")
            false
        }
    }

    override suspend fun getRssTemplate(url: String): RssFeed? {
        return xmlParser.fetchAndParseRss(url)
    }

    companion object {
        private val TAG = DSignageRepositoryImpl::class.simpleName
        private const val FILENAME_UPDATE = "DSignage.apk"
    }
}