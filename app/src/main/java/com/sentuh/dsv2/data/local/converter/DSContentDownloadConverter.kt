package com.sentuh.dsv2.data.local.converter

import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import com.sentuh.dsv2.data.local.entity.model.LayoutListEntity

/**
 * @author riezky maisyar
 */

class DSContentDownloadConverter {

    @TypeConverter
    fun fromJson(json: String): LayoutListEntity {
        val gson = Gson()
        return gson.fromJson(json, LayoutListEntity::class.java)
    }

    @TypeConverter
    fun toJson(dsContent: LayoutListEntity): String {
        val gson = Gson()
        return gson.toJson(dsContent)
    }
}