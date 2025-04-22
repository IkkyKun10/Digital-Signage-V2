package com.sentuh.dsv2.data.repository

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.room.withTransaction
import com.sentuh.dsv2.BuildConfig
import com.sentuh.dsv2.data.local.db.DSignageDb
import com.sentuh.dsv2.data.remote.api.ApiClient
import com.sentuh.dsv2.data.remote.model.DownloadContentDto
import com.sentuh.dsv2.data.remote.model.ErrorResponse
import com.sentuh.dsv2.data.remote.model.LoginDto
import com.sentuh.dsv2.data.remote.model.RegisterDto
import com.sentuh.dsv2.data.remote.model.WebSocketDto
import com.sentuh.dsv2.data.remote.payload.LoginPayload
import com.sentuh.dsv2.data.remote.payload.RegisterPayload
import com.sentuh.dsv2.data.remote.pusher.AndroidPusherConnectSource
import com.sentuh.dsv2.data.remote.ws.WebSocketDataSource
import com.sentuh.dsv2.data.utils.ErrorType
import com.sentuh.dsv2.data.utils.FileUtils
import com.sentuh.dsv2.data.utils.Resource
import com.sentuh.dsv2.domain.model.DownloadContentDomain
import com.sentuh.dsv2.domain.model.LoginDomain
import com.sentuh.dsv2.domain.model.RegisterDomain
import com.sentuh.dsv2.domain.model.SubscribeToChannelModel
import com.sentuh.dsv2.domain.model.WebSocketDomain
import com.sentuh.dsv2.domain.repository.DSignageRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import io.ktor.client.call.body
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.utils.io.errors.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import java.io.File
import javax.inject.Inject
import androidx.core.net.toUri
import kotlinx.coroutines.delay

/**
 * @author riezky maisyar
 */

class DSignageRepositoryImpl @Inject constructor(
    private val apiClient: ApiClient,
    private val webSocketDataSource: WebSocketDataSource,
    private val pusher: AndroidPusherConnectSource,
    private val db: DSignageDb,
    @ApplicationContext private val context: Context
) : DSignageRepository {
    override fun login(hostUrl: String, username: String, password: String): Flow<Resource<LoginDomain, ErrorResponse>> {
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
                    ))
                e.printStackTrace()
                return@flow
            } catch (e: ServerResponseException) {
                emit(
                    Resource.Error(
                        ErrorType.SERVER_EXCEPTION,
                        e.response.body<ErrorResponse>().message ?: e.message,
                        null
                    ))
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
                    ))
                e.printStackTrace()
                return@flow
            } catch (e: ServerResponseException) {
                emit(
                    Resource.Error(
                        ErrorType.SERVER_EXCEPTION,
                        e.response.body<ErrorResponse>().message ?: e.message,
                        null
                    ))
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
        idDevice: String
    ): Flow<Resource<DownloadContentDomain, ErrorResponse>> {
        return flow {
            emit(Resource.Loading())

            val response: DownloadContentDto = try {
                apiClient.getContentMedia(hostUrl, idContent, idDevice).body<DownloadContentDto>()
            } catch (e: ClientRequestException) {
                emit(
                    Resource.Error(
                        ErrorType.CLIENT_EXCEPTION,
                        e.response.body<ErrorResponse>().message ?: e.message,
                        null
                    ))
                e.printStackTrace()
                return@flow
            } catch (e: ServerResponseException) {
                emit(
                    Resource.Error(
                        ErrorType.SERVER_EXCEPTION,
                        e.response.body<ErrorResponse>().message ?: e.message,
                        null
                    ))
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

    override fun connectForContentDSignageWebSockets(): Flow<WebSocketDto> {
        return webSocketDataSource.connectForContentDSignageWebSockets()
    }

    override fun getPusherFromServer(idDevice: String): Flow<String> {
        return pusher.getDataFromServer(idDevice)
    }

    override suspend fun subscribeToChannel(data: SubscribeToChannelModel) {
        webSocketDataSource.subscribeToChannel(data)
    }

    override suspend fun insertWebSocketEvent(data: WebSocketDomain, idDevice: Int) {
        try {
            val entity = data.toEntity(idDevice)
            db.dao.upsertWebSocketEvent(entity)
            Log.d(TAG, "insertWebSocketEvent to DB: Success!")
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e(TAG, "insertWebSocketEvent to DB: Failed")
        }
    }

    override fun getWebSocketEvent(idDevice: String): Flow<WebSocketDomain?> {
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
        onFinish: (filePath: String) -> Unit
    ) {
        val directoryResource = File(FileUtils.dirResource)
        val filesResource = directoryResource.listFiles()?.map { it.name }
        if (filesResource?.contains(nameFile)?.not() == true) {
            apiClient.downloadFileContent(urlDownload, nameFile, context, onFinish)
        } else {
            Log.e(TAG, "downloadFileContent: $nameFile File content is available, Download ignore...!")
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
            val request = DownloadManager.Request(url.toUri()).apply {
                setMimeType("application/vnd.android.package-archive")
                setTitle("Mengunduh Pembaruan")
                setDescription("Harap tunggu hingga unduhan selesai.")
                setDestinationInExternalPublicDir(FileUtils.dirUpdate, fileName)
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

    companion object {
        private val TAG = DSignageRepositoryImpl::class.simpleName
        private const val FILENAME_UPDATE = "DSignage.apk"
    }
}