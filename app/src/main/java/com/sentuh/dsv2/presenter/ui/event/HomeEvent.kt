package com.sentuh.dsv2.presenter.ui.event

import com.sentuh.dsv2.domain.model.FaceDetection
import com.sentuh.dsv2.domain.model.MediaAnalyticItemDomain
import me.jahnen.libaums.core.fs.UsbFile

/**
 * @author riezky maisyar
 */

sealed interface HomeEvent {
    data object RefreshContent : HomeEvent
    data object UpdateApplication: HomeEvent
    data object RefreshTemplate : HomeEvent
    data object OnSearchClicked : HomeEvent

    data class InsertMediaItemToEntity(
        val mediaItem: MediaAnalyticItemDomain
    ) : HomeEvent

    data class OnSearchQueryChange(
        val query: String
    ) : HomeEvent

    data class OnPickTemplateResult(val templateId: Int) : HomeEvent

    data object OnGetListFileFromUSB : HomeEvent

    data class OnActionCopyFileToExternalStorage(val usbFile: UsbFile) : HomeEvent

    data class OnSaveCurrentContentToInternalStorage(
        val currentContent: FaceDetection
    ) : HomeEvent

    data class OnRequestRssFromXmlWebsite(val url: String) : HomeEvent
}