package com.sentuh.dsv2.data.local.db

import androidx.annotation.Keep
import androidx.room.Database
import androidx.room.RoomDatabase
import com.sentuh.dsv2.data.local.dao.DSignageDao
import com.sentuh.dsv2.data.local.entity.model.RegisterEntity

/**
 * @author riezky maisyar
 */

@Database(
    entities = [RegisterEntity::class],
    version = 1,
    exportSchema = false
)
//@TypeConverters(value = [DSContentConverter::class])
@Keep
abstract class DSignageDb : RoomDatabase() {
    abstract val dao: DSignageDao
}