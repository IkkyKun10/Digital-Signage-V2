package com.sentuh.dsv2.domain.use_case

import com.sentuh.dsv2.domain.model.SubscribeToChannelModel
import com.sentuh.dsv2.domain.repository.DSignageRepository
import javax.inject.Inject

/**
 * @author riezky maisyar
 */

class DSignageUseCase @Inject constructor(
    private val repository: DSignageRepository
) {
    fun connectForContentDSignageWebSockets() =
        repository.connectForContentDSignageWebSockets()

    fun getPusherFromServer(idDevice: String) = repository.getPusherFromServer(idDevice)

    suspend fun subsribeToChannel(data: SubscribeToChannelModel) =
        repository.subscribeToChannel(data)

    suspend fun initWebSocket(wsUrl: String) = repository.initWebSocket(wsUrl)

    suspend fun closeWebSocket() = repository.closeWebSocket()
}