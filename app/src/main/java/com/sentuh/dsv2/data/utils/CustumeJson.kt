package com.sentuh.dsv2.data.utils

import kotlinx.serialization.json.Json

/**
 * @author riezky maisyar
 */

val jsonOption = Json {
    encodeDefaults = true
    ignoreUnknownKeys = true
    prettyPrint = true
    isLenient = true
}