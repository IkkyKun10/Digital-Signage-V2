package com.sentuh.dsv2.data.remote.payload

import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class LoginPayload(
    val email: String,
    val password: String
)