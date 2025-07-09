package com.sentuh.dsv2.data.remote.model

import com.sentuh.dsv2.domain.model.TemplateInfoDomain
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class TemplateInfoDto(

	@SerialName("template")
	val template: Template? = null,

	@SerialName("message")
	val message: String? = null,

	@SerialName("status")
	val status: Boolean? = null
) {
	fun toDomain(): TemplateInfoDomain {
		return TemplateInfoDomain(
			template = template,
			message = message,
			status = status
		)
	}
}

@Serializable
data class Template(

	@SerialName("orientation")
	val orientation: String? = null,

	@SerialName("approval")
	val approval: String? = null,

	@SerialName("description")
	val description: String? = null,

	@SerialName("created_at")
	val createdAt: String? = null,

	@SerialName("version")
	val version: Int? = null,

	@SerialName("created_by")
	val createdBy: Int? = null,

	@SerialName("content")
	val content: JsonElement? = null,

	@SerialName("updated_at")
	val updatedAt: String? = null,

	@SerialName("name")
	val name: String? = null,

	@SerialName("updated_by")
	val updatedBy: Int? = null,

	@SerialName("width")
	val width: Int? = null,

	@SerialName("template_id")
	val templateId: Int? = null,

	@SerialName("id")
	val id: Int? = null,

	@SerialName("status")
	val status: String? = null,

	@SerialName("height")
	val height: Int? = null
)
