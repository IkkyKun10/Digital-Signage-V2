package com.sentuh.dsv2.domain.model

import com.sentuh.dsv2.data.local.entity.model.MediaAnalyticItemEntity

/**
 * @author riezky maisyar
 */

data class MediaAnalyticItemDomain(
    val id: Int,
    val deviceId: Int,
    val filename: String? = null,
    val impression: Int? = null,
    val clicks: Int? = null,
    val people: Int? = 0,
    val male: Int? = 0,
    val female: Int? = 0,
    val baby: Int? = 0,
    val kid: Int? = 0,
    val teen: Int? = 0,
    val juvenile: Int? = 0,
    val adult: Int? = 0,
    val mature: Int? = 0,
    val old: Int? = 0,
    val oldest: Int? = 0,
) {
    fun toEntity() = MediaAnalyticItemEntity(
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
