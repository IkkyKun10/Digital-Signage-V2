package com.sentuh.dsv2.data.local.entity.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sentuh.dsv2.data.remote.payload.MediaAnalyticItem
import com.sentuh.dsv2.domain.model.MediaAnalyticItemDomain

/**
 * @author riezky maisyar
 */

@Entity(tableName = "media_analytics")
data class MediaAnalyticItemEntity(
    @PrimaryKey(autoGenerate = false)
    var filename: String = "",
    var id: Int = 0,
    var deviceId: Int,
    var impression: Int = 0,
    var clicks: Int = 0,
    var people: Int? = 0,
    var male: Int? = 0,
    var female: Int? = 0,
    var baby: Int? = 0,
    var kid: Int? = 0,
    var teen: Int? = 0,
    var juvenile: Int? = 0,
    var adult: Int? = 0,
    var mature: Int? = 0,
    var old: Int? = 0,
    var oldest: Int? = 0,
) {
    fun toPayload() = MediaAnalyticItem(
        id = id,
        deviceId = deviceId,
        filename = filename,
        impression = impression,
        clicks = clicks,
        people = people,
        male = male,
        female = female,
        baby = baby,
        kid = kid,
        teen = teen,
        juvenile = juvenile,
        adult = adult,
        mature = mature,
        old = old,
        oldest = oldest
    )

    fun toDomain() = MediaAnalyticItemDomain(
        id = id,
        deviceId = deviceId,
        filename = filename,
        impression = impression,
        clicks = clicks,
        people = people,
        male = male,
        female = female,
        baby = baby,
        kid = kid,
        teen = teen,
        juvenile = juvenile,
        adult = adult,
        mature = mature,
        old = old,
        oldest = oldest
    )
}