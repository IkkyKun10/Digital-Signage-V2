package com.sentuh.dsv2.domain.model.migration

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class DeviceAnalyticsDto(

	@SerialName("sn_device")
	val snDevice: String? = null,

	@SerialName("wifi_level")
	val wifiLevel: Int? = null,

	@SerialName("ip_local")
	val ipLocal: String? = null,

	@SerialName("os")
	val os: String? = null,

	@SerialName("token_")
	val token: String? = null,

	@SerialName("latitude")
	val latitude: Double? = null,

	@SerialName("created_at")
	val createdAt: String? = null,

	@SerialName("serial_number")
	val serialNumber: String? = null,

	@SerialName("ip_address")
	val ipAddress: String? = null,

	@SerialName("battery")
	val battery: Int? = null,

	@SerialName("camera_enabled")
	val cameraEnabled: String? = null,

	@SerialName("gps_enabled")
	val gpsEnabled: String? = null,

	@SerialName("uptime")
	val uptime: Int? = null,

	@SerialName("device_name")
	val deviceName: String? = null,

	@SerialName("updated_at")
	val updatedAt: String? = null,

	@SerialName("jenis_produk")
	val jenisProduk: String? = null,

	@SerialName("device_code")
	val deviceCode: String? = null,

	@SerialName("total_space")
	val totalSpace: Int? = null,

	@SerialName("template_id")
	val templateId: Int? = null,

	@SerialName("id")
	val id: Int? = null,

	@SerialName("free_space")
	val freeSpace: Int? = null,

	@SerialName("longitude")
	val longitude: Double? = null,

	@SerialName("status")
	val status: String? = null
)
