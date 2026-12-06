package com.sentuh.dsv2.domain.model.migration

import com.sentuh.dsv2.domain.model.DataDomain
import com.sentuh.dsv2.domain.model.LayoutDomain
import com.sentuh.dsv2.domain.model.ResourceDomain
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class ViewsDto(

	@SerialName("background-color")
	val backgroundColor: String? = null,

	@SerialName("data")
	val data: List<DataItem>? = null,

	@SerialName("background-image-url")
	val backgroundImageUrl: String? = null,

	@SerialName("name")
	val name: String? = null,

	@SerialName("description")
	val description: String? = null,

	@SerialName("id")
	val id: Int? = null,

	@SerialName("background-image")
	val backgroundImage: String? = null,

	@SerialName("time")
	val time: String? = null
) {
	fun toDomain() = LayoutDomain(
		backgroundColor = backgroundColor,
		backgroundImage = backgroundImage,
		backgroundImageUrl = backgroundImageUrl,
		description = description,
		id = id,
		name = name,
		time = time,
		data = data?.map { it.toDomain() },
	)
}

@Serializable
data class DataItem(

	@SerialName("z-index")
	val zIndex: Int? = null,

	@SerialName("last_width")
	val lastWidth: String? = null,

	@SerialName("last_y")
	val lastY: String? = null,

	@SerialName("description")
	val description: String? = null,

	@SerialName("resources")
	val resources: List<ResourcesItem>? = null,

	@SerialName("last_height")
	val lastHeight: String? = null,

	@SerialName("straight")
	val straight: Boolean? = null,

	@SerialName("ftype")
	val ftype: String? = null,

	@SerialName("rot")
	val rot: Int? = null,

	@SerialName("last_x")
	val lastX: String? = null,

	@SerialName("name")
	val name: String? = null,

	@SerialName("x")
	val x: String? = null,

	@SerialName("width")
	val width: String? = null,

	@SerialName("y")
	val y: String? = null,

	@SerialName("height")
	val height: String? = null
) {
	fun toDomain() = DataDomain(
		description = description,
		ftype = ftype,
		height = height,
		name = name,
		rot = rot,
		straight = straight,
		width = width,
		x = x,
		y = y,
		zIndex = zIndex,
		resources = resources?.map { it.toDomain() },
	)
}

@Serializable
data class ResourcesItem(

	@SerialName("button")
	val button: String? = null,

	@SerialName("highlight")
	val highlight: String? = null,

	@SerialName("resource")
	val resource: String? = null,

	@SerialName("waktu")
	val waktu: Int? = null,

	@SerialName("description")
	val description: String? = null,

	@SerialName("url_resource")
	val urlResource: String? = null,

	@SerialName("id")
	val id: Int? = null,

	@SerialName("event")
	val event: String? = null
) {
	fun toDomain() = ResourceDomain(
		button = button,
		description = description,
		highlight = highlight,
		id = id,
		resource = resource,
		urlResource = urlResource,
		waktu = waktu
	)
}
