package com.sentuh.dsv2.data.repository

import android.content.Context
import android.util.Log
import androidx.room.withTransaction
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
import io.ktor.client.call.body
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.utils.io.errors.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerializationException
import java.io.File
import javax.inject.Inject

/**
 * @author riezky maisyar
 */

class DSignageRepositoryImpl @Inject constructor(
    private val apiClient: ApiClient,
    private val webSocketDataSource: WebSocketDataSource,
    private val pusher: AndroidPusherConnectSource,
    private val db: DSignageDb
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

    companion object {
        private val TAG = DSignageRepositoryImpl::class.simpleName
    }
}