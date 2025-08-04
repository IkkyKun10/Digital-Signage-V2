package com.sentuh.dsv2.data.remote.model

import com.sentuh.dsv2.domain.model.TimeServerDomain
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class TimeServerDto(

	@SerialName("data")
	val data: DataTime? = null,

	@SerialName("message")
	val message: String? = null,

	@SerialName("status")
	val status: Boolean? = null
) {
	fun toDomain() = TimeServerDomain(
		date = data?.date,
		time = data?.time
	)
}

@Serializable
data class DataTime(

	@SerialName("date")
	val date: String? = null,

	@SerialName("time")
	val time: String? = null
)
