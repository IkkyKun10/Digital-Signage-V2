package com.sentuh.dsv2.domain.repository

import com.sentuh.dsv2.data.remote.model.ErrorResponse
import com.sentuh.dsv2.data.remote.model.WebSocketDto
import com.sentuh.dsv2.data.remote.payload.RegisterPayload
import com.sentuh.dsv2.data.utils.Resource
import com.sentuh.dsv2.domain.model.LoginDomain
import com.sentuh.dsv2.domain.model.RegisterDomain
import com.sentuh.dsv2.domain.model.SubscribeToChannelModel
import com.sentuh.dsv2.domain.model.WebSocketDomain
import kotlinx.coroutines.flow.Flow

/**
 * @author riezky maisyar
 */

interface DSignageRepository {
    fun login(hostUrl: String, username: String, password: String):
            Flow<Resource<LoginDomain, ErrorResponse>>

    fun registerDevice(hostUrl: String, registerPayload: RegisterPayload, token: String) :
            Flow<Resource<RegisterDomain, ErrorResponse>>

    fun connectForContentDSignageWebSockets() : Flow<WebSocketDto>

    suspend fun initWebSocket(wsUrl: String)

    fun getPusherFromServer(idDevice: String) : Flow<String>

    suspend fun subscribeToChannel(data: SubscribeToChannelModel)
    suspend fun closeWebSocket()
}