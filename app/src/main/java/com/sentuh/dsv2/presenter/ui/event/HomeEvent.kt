package com.sentuh.dsv2.presenter.ui.event

/**
 * @author riezky maisyar
 */

sealed interface HomeEvent {
    data object RefreshContent : HomeEvent
    data object UpdateApplication: HomeEvent
}