package com.sentuh.dsv2.data.local.converter

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.sentuh.dsv2.data.local.entity.model.ListMediaAnalytic
import kotlin.jvm.java

/**
 * @author riezky maisyar
 */

class MediaParamsConverter {

    @TypeConverter
    fun toJson(value: ListMediaAnalytic) : String {
        val gson = Gson()
        return gson.toJson(value)
    }

    @TypeConverter
    fun fromJson(json: String): ListMediaAnalytic {
        val gson = Gson()
        return gson.fromJson(json, ListMediaAnalytic::class.java)
    }
}