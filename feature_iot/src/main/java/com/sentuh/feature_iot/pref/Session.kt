package com.sentuh.feature_iot.pref

import android.content.Context
import android.content.SharedPreferences

class Session(context: Context) {

    private val sp : SharedPreferences by lazy {
        context.getSharedPreferences(SESSION_NAME, Context.MODE_PRIVATE)
    }

    private val spe : SharedPreferences.Editor by lazy {
        sp.edit()
    }

    fun clear() {
        spe.clear().apply()
    }

    var deviceName: String
        get() = sp.getString(DEVICE_NAME, "Kiosk") ?: ""
        set(value) = spe.putString(DEVICE_NAME, value).apply()

    var baseUrl: String
        get() = sp.getString(BASE_URL, "https://www.example.com") ?: ""
        set(value) = spe.putString(BASE_URL, value).apply()

    var deviceAddress: String
        get() = sp.getString(DEVICE_ADDRESS, "BSD") ?: ""
        set(value) = spe.putString(DEVICE_ADDRESS, value).apply()

    var longitude: String
        get() = sp.getString(LONGITUDE, "-6.29934") ?: ""
        set(value) = spe.putString(LONGITUDE, value).apply()

    var latitude: String
        get() = sp.getString(LATITUDE, "106.68889") ?: ""
        set(value) = spe.putString(LATITUDE, value).apply()

    var roomDevvcal: String
        get() = sp.getString(ROOM_DEVVCALL, "dummy") ?: ""
        set(value) = spe.putString(ROOM_DEVVCALL, value).apply()

    var printQueue: String
        get() = sp.getString(PRINT_QUEUE, "007") ?: ""
        set(value) = spe.putString(PRINT_QUEUE, value).apply()

    var printTitle: String
        get() = sp.getString(PRINT_TITLE, "SENTUH") ?: ""
        set(value) = spe.putString(PRINT_TITLE, value).apply()

    var printAddress: String
        get() = sp.getString(PRINT_ADDRESS, "Gedung Cyber") ?: ""
        set(value) = spe.putString(PRINT_ADDRESS, value).apply()

    companion object {
        private const val SESSION_NAME = "Session"
        private const val DEVICE_NAME = "device name"
        private const val BASE_URL = "base url"
        private const val DEVICE_ADDRESS = "device address"
        private const val LONGITUDE = "longitude"
        private const val LATITUDE = "latitude"
        private const val ROOM_DEVVCALL = "room devvcall"
        private const val PRINT_TITLE = "print title"
        private const val PRINT_QUEUE = "print queue"
        private const val PRINT_ADDRESS = "print address"
    }
}