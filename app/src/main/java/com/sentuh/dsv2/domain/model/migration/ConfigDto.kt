package com.sentuh.dsv2.domain.model.migration

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class ConfigDto(

	@SerialName("server")
	val server: String? = null,

	@SerialName("password")
	val password: String? = null,

	@SerialName("base_url")
	val baseUrl: String? = null,

	@SerialName("description")
	val description: String? = null,

	@SerialName("id")
	val id: Int? = null,

	@SerialName("temporary_content_template_id")
	val temporaryContentTemplateId: Int? = null,

	@SerialName("websocket_url")
	val websocketUrl: String? = null,

	@SerialName("is_campaign")
	val isCampaign: Boolean? = null,

	@SerialName("version")
	val version: Int? = null,

	@SerialName("campaign_id")
	val campaignId: Int? = null
)
