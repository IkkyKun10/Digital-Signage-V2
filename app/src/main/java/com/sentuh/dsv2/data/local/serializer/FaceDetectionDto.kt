package com.sentuh.dsv2.data.local.serializer

import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class FaceDetectionDto(
    val deviceId: String,
    val templateId: String,
    val resourcesId: List<String>,
)