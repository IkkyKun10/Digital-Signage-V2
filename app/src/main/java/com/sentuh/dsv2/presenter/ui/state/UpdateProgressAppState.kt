package com.sentuh.dsv2.presenter.ui.state

sealed interface UpdateAppEvent {
    data class UpdateProgressAppState(
        val progress: Float = 1f,
        val message: String? = null
    ) : UpdateAppEvent

    data class FinishedUpdate(val message: String? = null) : UpdateAppEvent
    data class FailedUpdate(val message: String? = null) : UpdateAppEvent
    data object FinishedDownloadContent : UpdateAppEvent
}
