package com.sentuh.dsv2.data.local.db

import androidx.annotation.Keep
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.sentuh.dsv2.data.local.converter.DSContentDownloadConverter
import com.sentuh.dsv2.data.local.dao.DSignageDao
import com.sentuh.dsv2.data.local.entity.model.DownloadContentEntity
import com.sentuh.dsv2.data.local.entity.model.RegisterEntity
import com.sentuh.dsv2.data.local.entity.model.WebSocketEntity

/**
 * @author riezky maisyar
 */

@Database(
    entities = [
        RegisterEntity::class,
        DownloadContentEntity::class,
        WebSocketEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(value = [DSContentDownloadConverter::class])
@Keep
abstract class DSignageDb : RoomDatabase() {
    abstract val dao: DSignageDao
}