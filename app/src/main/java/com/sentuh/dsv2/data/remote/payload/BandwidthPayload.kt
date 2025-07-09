package com.sentuh.dsv2.data.remote.payload

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class BandwidthPayload(
    @SerialName("bandwidth")
    val bandwidth: String,
    @SerialName("device_id")
    val deviceId: String,
)