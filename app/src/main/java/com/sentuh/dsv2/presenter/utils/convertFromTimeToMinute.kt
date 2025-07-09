package com.sentuh.dsv2.presenter.utils

import android.util.Log
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/**
 * @author riezky maisyar
 */

fun String.convertFromTimeToMinute(): Int {
    val formatter = DateTimeFormatter.ofPattern("HH:mm")
    return try {
        val time = LocalTime.parse(this, formatter)
        time.hour * 60 + time.minute
    } catch (e: DateTimeParseException) {
        Log.e("ConvertFromTimeToMinute", "convertFromTimeToMinute: ${e.message}")
        5
    }
}