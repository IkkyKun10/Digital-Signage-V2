package com.sentuh.dsv2.domain.model

import com.sentuh.dsv2.data.local.serializer.FaceDetectionDto

/**
 * @author riezky maisyar
 */

data class FaceDetection(
    val deviceId: String,
    val templateId: String,
    val resourcesId: List<String>,
) {
    fun toSerializer() : FaceDetectionDto {
        return FaceDetectionDto(
            deviceId = deviceId,
            templateId = templateId,
            resourcesId = resourcesId
        )
    }
}