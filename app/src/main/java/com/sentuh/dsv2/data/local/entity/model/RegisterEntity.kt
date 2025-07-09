package com.sentuh.dsv2.data.local.entity.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sentuh.dsv2.domain.model.RegisterDomain

/**
 * @author riezky maisyar
 */

@Entity(tableName = "register_data_cms")
data class RegisterEntity(
    @PrimaryKey var deviceCode: String = "id-",

    var statusResponse: Boolean? = null,
    var message: String? = null,
    var lastStartup: String? = null,
    var wifiLevel: String? = null,
    var ipLocal: String? = null,
    var iotTopic: String? = null,
    var token: String? = null,
    var latitude: String? = null,
    var description: String? = null,
    var createdAt: String? = null,
    var iotDevice: Int? = null,
    var battery: String? = null,
    var areaId: String? = null,
    var activateDeviceCode: String? = null,
    var wattage: Int? = null,
    var deviceName: String? = null,
    var usbEnabled: String? = null,
    var updatedAt: String? = null,
    var macAddress: String? = null,
    var totalSpace: String? = null,
    var temperature: Int? = null,
    var appRunning: Int? = null,
    var id: Int? = null,
    var longitude: String? = null,
    var snDevice: String? = null,
    var os: String? = null,
    var companyId: String? = null,
    var bandwidth: Double? = null,
    var serialNumber: String? = null,
    var ipAddress: String? = null,
    var statusByIot: Int? = null,
    var version: String? = null,
    var uptime: String? = null,
    var iotSchedule: Int? = null,
    var groupId: String? = null,
    var iotDeviceStatus: Int? = null,
    var jenisProduk: String? = null,
    var templateId: String? = null,
    var freeSpace: String? = null,
    var status: String? = null
) {
    fun toRegisterDomain(): RegisterDomain {
        return RegisterDomain(
            message = message,
            statusResponse = statusResponse,
            deviceName = deviceName,
            deviceCode = deviceCode,
            templateId = templateId,
            status = status,
            freeSpace = freeSpace,
            jenisProduk = jenisProduk,
            groupId = groupId,
            iotSchedule = iotSchedule,
            uptime = uptime,
            version = version,
            statusByIot = statusByIot,
            ipAddress = ipAddress,
            serialNumber = serialNumber,
            bandwidth = bandwidth,
            companyId = companyId,
            os = os,
            snDevice = snDevice,
            longitude = longitude,
            id = id,
            appRunning = appRunning,
            temperature = temperature,
            totalSpace = totalSpace,
            macAddress = macAddress,
            updatedAt = updatedAt,
            usbEnabled = usbEnabled,
            wattage = wattage,
            activateDeviceCode = activateDeviceCode,
            areaId = areaId,
            battery = battery,
            iotDevice = iotDevice,
            createdAt = createdAt,
            description = description,
            latitude = latitude,
            token = token,
            iotTopic = iotTopic,
            ipLocal = ipLocal,
            wifiLevel = wifiLevel,
            lastStartup = lastStartup,
        )
    }
}