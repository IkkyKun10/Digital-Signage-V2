package com.sentuh.dsv2.data.remote.payload

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


/**
 * @author riezky maisyar
 */

@Serializable
data class StatusDownloadPayload(
    @SerialName("template_id")
    val templateId: Int,
    @SerialName("device_id")
    val deviceId: String,
    @SerialName("template_status")
    val templateStatus: String,
    @SerialName("version")
    val templateVersion: Int
)
