package com.sentuh.dsv2.data.local.converter

import androidx.room.TypeConverter
import com.google.gson.Gson

/**
 * @author riezky maisyar
 */

class DSContentConverter {

    @TypeConverter
    fun fromJson(json: String): DSContent {
        val gson = Gson()
        return gson.fromJson(json, DSContent::class.java)
    }

    @TypeConverter
    fun toJson(dsContent: List<String>): String {
        val gson = Gson()
        return gson.toJson(dsContent)
    }

    //Dummy Data class
    data class DSContent(
        val list: List<String>
    )
}