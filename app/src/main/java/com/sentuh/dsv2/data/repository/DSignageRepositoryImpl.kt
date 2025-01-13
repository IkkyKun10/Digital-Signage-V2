package com.sentuh.dsv2.data.repository

import com.sentuh.dsv2.data.remote.api.ApiClient
import com.sentuh.dsv2.data.remote.model.ErrorResponse
import com.sentuh.dsv2.data.remote.model.LoginDto
import com.sentuh.dsv2.data.remote.model.RegisterDto
import com.sentuh.dsv2.data.remote.model.WebSocketDto
import com.sentuh.dsv2.data.remote.payload.LoginPayload
import com.sentuh.dsv2.data.remote.payload.RegisterPayload
import com.sentuh.dsv2.data.remote.pusher.AndroidPusherConnectSource
import com.sentuh.dsv2.data.remote.ws.WebSocketDataSource
import com.sentuh.dsv2.data.utils.ErrorType
import com.sentuh.dsv2.data.utils.Resource
import com.sentuh.dsv2.domain.model.DataWebSocket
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
import kotlinx.serialization.json.Json
import javax.inject.Inject

/**
 * @author riezky maisyar
 */

class DSignageRepositoryImpl @Inject constructor(
    private val apiClient: ApiClient,
    private val webSocketDataSource: WebSocketDataSource,
    private val pusher: AndroidPusherConnectSource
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

    override suspend fun closeWebSocket() {
        webSocketDataSource.close()
    }
}