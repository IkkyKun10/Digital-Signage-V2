package com.sentuh.dsv2.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.sentuh.dsv2.data.local.entity.model.RegisterEntity
import kotlinx.coroutines.flow.Flow

/**
 * @author riezky maisyar
 */

@Dao
interface DSignageDao {
    @Query("SELECT * FROM register_data_cms WHERE deviceCode = :deviceCodeId LIMIT 1")
    fun getDeviceRegister(deviceCodeId: String): Flow<RegisterEntity>

    @Upsert
    suspend fun upsert(registerEntity: RegisterEntity)
}