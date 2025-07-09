package com.sentuh.dsv2.data.remote.payload

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class MediaParamsPayload(
    @SerialName("template_id")
    val templateId: Int,

    @SerialName("campaign_id")
    val campaignId: Int = 0,

    @SerialName("medias")
    val medias: List<MediaAnalyticItem>? = null
)