package com.sentuh.dsv2.data.remote.payload

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @author riezky maisyar
 */

@Serializable
data class MediaAnalyticItem (
    @SerialName("id")
    var id: Int? = null,

    @SerialName("device_id")
    var deviceId: Int? = null,

    @SerialName("filename")
    var filename: String? = null,

    @SerialName("impression")
    var impression: Int? = null,

    @SerialName("clicks")
    var clicks: Int? = null,

    @SerialName("people")
    var people: Int? = 0,

    @SerialName("male")
    var male: Int? = 0,

    @SerialName("female")
    var female: Int? = 0,

    @SerialName("baby")
    var baby: Int? = 0,

    @SerialName("kid")
    var kid: Int? = 0,

    @SerialName("teen")
    var teen: Int? = 0,

    @SerialName("juvenile")
    var juvenile: Int? = 0,

    @SerialName("adult")
    var adult: Int? = 0,

    @SerialName("mature")
    var mature: Int? = 0,

    @SerialName("old")
    var old: Int? = 0,

    @SerialName("oldest")
    var oldest: Int? = 0
)