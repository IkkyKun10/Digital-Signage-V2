package com.sentuh.dsv2.presenter.ui.event

import com.sentuh.dsv2.domain.model.MediaAnalyticItemDomain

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

    data class onPickTemplateResult(val templateId: Int) : HomeEvent
}