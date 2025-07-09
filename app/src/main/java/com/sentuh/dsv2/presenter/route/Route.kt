package com.sentuh.dsv2.presenter.route

import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

sealed interface Route {

    @Serializable
    data object Home : Route

    @Serializable
    data object Content : Route

    @Serializable
    data object Setting: Route

    @Serializable
    data object Splash: Route
}