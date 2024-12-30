package com.sentuh.dsv2.domain.model

import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class FormRegisterDevice(
    val deviceName: String,
    val serialNumber: String,
    val macAddress: String,
    val wifiLevelDevice: String,
    val latitude: String,
    val longitude: String,
    val totalSpaceDevice: String,
    val freeSpaceDevice: String,
    val uptime: String
)