package com.sentuh.dsv2.data.remote.payload

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class RegisterPayload(
    @SerialName("device_code")
    val deviceCode: String,

    @SerialName("device_name")
    val deviceName: String,

    @SerialName("mac_address")
    val macAddress: String,

    @SerialName("jenis_produk")
    val jenisProduk: String = "DS-Android",

    @SerialName("wifi_level")
    val wifiLevel: String,

    @SerialName("sn_device")
    val snDevice: String,

    @SerialName("latitude")
    val latitude: String,

    @SerialName("longitude")
    val longitude: String,

    @SerialName("total_space")
    val totalSpace: String,

    @SerialName("free_space")
    val freeSpace: String,

    @SerialName("uptime")
    val uptime: String,
)