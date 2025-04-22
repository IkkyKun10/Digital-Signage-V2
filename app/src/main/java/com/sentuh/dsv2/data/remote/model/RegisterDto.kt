package com.sentuh.dsv2.data.remote.model

import androidx.annotation.Keep
import com.sentuh.dsv2.data.local.entity.model.RegisterEntity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Keep
@Serializable
data class RegisterDto(

    @SerialName("message")
    val message: String? = null,

    @SerialName("device")
    val device: Device? = null,

    @SerialName("status")
    val status: Boolean? = null
) {
    fun toRegisterEntity() : RegisterEntity {
        return RegisterEntity(
            message = message,
            statusResponse = status,
            deviceName = device?.deviceName,
            deviceCode = device?.deviceCode.toString(),
            templateId = device?.templateId,
            status = device?.status,
            freeSpace = device?.freeSpace,
            jenisProduk = device?.jenisProduk,
            groupId = device?.groupId,
            iotSchedule = device?.iotSchedule,
            uptime = device?.uptime,
            version = device?.version,
            statusByIot = device?.statusByIot,
            ipAddress = device?.ipAddress,
            serialNumber = device?.serialNumber,
            bandwidth = device?.bandwidth,
            companyId = device?.companyId,
            os = device?.os,
            snDevice = device?.snDevice,
            longitude = device?.longitude,
            id = device?.id,
            appRunning = device?.appRunning,
            temperature = device?.temperature,
            totalSpace = device?.totalSpace,
            macAddress = device?.macAddress,
            updatedAt = device?.updatedAt,
            usbEnabled = device?.usbEnabled,
            wattage = device?.wattage,
            activateDeviceCode = device?.activateDeviceCode,
            areaId = device?.areaId,
            battery = device?.battery,
            iotDevice = device?.iotDevice,
            createdAt = device?.createdAt,
            description = device?.description,
            latitude = device?.latitude,
            token = device?.token,
            iotTopic = device?.iotTopic,
            ipLocal = device?.ipLocal,
            wifiLevel = device?.wifiLevel,
            lastStartup = device?.lastStartup,
        )
    }
}

@Keep
@Serializable
data class Device(

    @SerialName("last_startup")
    val lastStartup: String? = null,

    @SerialName("wifi_level")
    val wifiLevel: String? = null,

    @SerialName("ip_local")
    val ipLocal: String? = null,

    @SerialName("iot_topic")
    val iotTopic: String? = null,

    @SerialName("token_")
    val token: String? = null,

    @SerialName("latitude")
    val latitude: String? = null,

    @SerialName("description")
    val description: String? = null,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("iot_device")
    val iotDevice: Int? = null,

    @SerialName("battery")
    val battery: String? = null,

    @SerialName("area_id")
    val areaId: String? = null,

    @SerialName("activate_device_code")
    val activateDeviceCode: String? = null,

    @SerialName("wattage")
    val wattage: Int? = null,

    @SerialName("device_name")
    val deviceName: String? = null,

    @SerialName("usb_enabled")
    val usbEnabled: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null,

    @SerialName("mac_address")
    val macAddress: String? = null,

    @SerialName("total_space")
    val totalSpace: String? = null,

    @SerialName("temperature")
    val temperature: Int? = null,

    @SerialName("app_running")
    val appRunning: Int? = null,

    @SerialName("id")
    val id: Int? = null,

    @SerialName("longitude")
    val longitude: String? = null,

    @SerialName("sn_device")
    val snDevice: String? = null,

    @SerialName("os")
    val os: String? = null,

    @SerialName("company_id")
    val companyId: String? = null,

    @SerialName("bandwidth")
    val bandwidth: Double? = null,

    @SerialName("serial_number")
    val serialNumber: String? = null,

    @SerialName("ip_address")
    val ipAddress: String? = null,

    @SerialName("status_by_iot")
    val statusByIot: Int? = null,

    @SerialName("version")
    val version: String? = null,

    @SerialName("uptime")
    val uptime: String? = null,

    @SerialName("iot_schedule")
    val iotSchedule: Int? = null,

    @SerialName("group_id")
    val groupId: String? = null,

    @SerialName("iot_device_status")
    val iotDeviceStatus: Int? = null,

    @SerialName("jenis_produk")
    val jenisProduk: String? = null,

    @SerialName("device_code")
    val deviceCode: String? = null,

    @SerialName("template_id")
    val templateId: String? = null,

    @SerialName("free_space")
    val freeSpace: String? = null,

    @SerialName("status")
    val status: String? = null
)