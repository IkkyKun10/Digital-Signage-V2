package com.sentuh.dsv2.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NotifyPusherDto(
    @SerialName("is_campaign")
    val isCampaign: Boolean? = null,

    @SerialName("template_id")
    val idContent: Int? = null,

    @SerialName("version")
    val version: Int? = null,

    @SerialName("is_new_content")
    val isNewContent: Boolean? = null,

    @SerialName("device_id")
    val deviceId: Int? = null,

    @SerialName("command")
    val campaignId: String? = null
)
