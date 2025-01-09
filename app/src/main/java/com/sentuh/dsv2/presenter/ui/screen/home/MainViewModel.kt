package com.sentuh.dsv2.presenter.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sentuh.dsv2.domain.local_persistent.DSignageDataStore
import com.sentuh.dsv2.domain.model.DataItemSubscribe
import com.sentuh.dsv2.domain.model.SubscribeToChannelModel
import com.sentuh.dsv2.domain.use_case.DSignageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import javax.inject.Inject

/**
 * @author riezky maisyar
 */

@HiltViewModel
class MainViewModel @Inject constructor(
    private val useCase: DSignageUseCase,
    private val dataStore: DSignageDataStore
) : ViewModel() {

    private suspend fun subscribeToChannelWS(wsUrl: String, idDevice: String) {
        if (wsUrl.isNotEmpty() && idDevice.isNotEmpty()) {
            val item = DataItemSubscribe(
                channel = "device-channel.$idDevice"
            )
            val data = SubscribeToChannelModel(
                data = item
            )
            useCase.subsribeToChannel(data)
        }
    }

    init {
        combine(
            dataStore.webSocketUrl.distinctUntilChanged(),
            dataStore.idDevice.distinctUntilChanged()
        ) { webSocketUrl, idDevice ->
            subscribeToChannelWS(webSocketUrl, idDevice)
        }.launchIn(viewModelScope)
    }
}