package com.sentuh.dsv2.data.remote.model


import androidx.annotation.Keep
import com.sentuh.dsv2.data.local.entity.model.DataEntity
import com.sentuh.dsv2.data.local.entity.model.LayoutListEntity
import com.sentuh.dsv2.data.local.entity.model.DownloadContentEntity
import com.sentuh.dsv2.data.local.entity.model.LayoutEntity
import com.sentuh.dsv2.data.local.entity.model.ResourceEntity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Keep
@Serializable
data class DownloadContentDto(
    @SerialName("campaign_id")
    val campaignId: String? = null,
    @SerialName("content_template_id")
    val contentTemplateId: Int? = null,
    @SerialName("is_campaign")
    val isCampaign: Boolean? = null,
    @SerialName("layouts")
    val layouts: List<Layout>? = null,
    @SerialName("message")
    val message: String? = null,
    @SerialName("status")
    val status: Boolean? = null
) {
    fun toEntity(idDevice: String) = DownloadContentEntity(
        campaignId = campaignId,
        contentTemplateId = contentTemplateId,
        isCampaign = isCampaign,
        listLayout = LayoutListEntity(layouts?.map { it.toEntity() }),
        message = message,
        status = status,
        idDevice = idDevice.toInt()
    )
}

@Keep
@Serializable
data class Layout(
    @SerialName("background-color")
    val backgroundColor: String? = null,
    @SerialName("background-image")
    val backgroundImage: String? = null,
    @SerialName("background-image-url")
    val backgroundImageUrl: String? = null,
    @SerialName("data")
    val `data`: List<Data>? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("id")
    val id: Int? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("time")
    val time: String? = null
) {
    fun toEntity() = LayoutEntity(
        backgroundColor = backgroundColor,
        backgroundImage = backgroundImage,
        backgroundImageUrl = backgroundImageUrl,
        description = description,
        id = id,
        name = name,
        time = time,
        data = data?.map { it.toEntity() },
    )
}

@Keep
@Serializable
data class Data(
    @SerialName("description")
    val description: String? = null,
    @SerialName("ftype")
    val ftype: String? = null,
    @SerialName("height")
    val height: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("resources")
    val resources: List<Resource>? = null,
    @SerialName("rot")
    val rot: Int? = null,
    @SerialName("straight")
    val straight: Boolean? = null,
    @SerialName("width")
    val width: String? = null,
    @SerialName("x")
    val x: String? = null,
    @SerialName("y")
    val y: String? = null,
    @SerialName("z-index")
    val zIndex: Int? = null
) {
    fun toEntity() = DataEntity(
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
        resources = resources?.map { it.toEntity() }
    )
}

@Keep
@Serializable
data class Resource(
    @SerialName("button")
    val button: String? = null,
    @SerialName("description")
    val description: String? = null,
    @SerialName("highlight")
    val highlight: String? = null,
    @SerialName("id")
    val id: Int? = null,
    @SerialName("resource")
    val resource: String? = null,
    @SerialName("url_resource")
    val urlResource: String? = null,
    @SerialName("waktu")
    val waktu: Int? = null
) {
    fun toEntity() = ResourceEntity(
        button = button,
        description = description,
        highlight = highlight,
        id = id,
        resource = resource,
        urlResource = urlResource,
        waktu = waktu
    )
}