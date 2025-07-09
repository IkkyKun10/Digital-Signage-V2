package com.sentuh.dsv2.data.remote.api

import io.ktor.resources.Resource

/**
 * @author riezky maisyar
 */

@Resource("/api")
class Api {
    @Resource("login")
    class Login(val parent: Api = Api())

    @Resource("v3/device")
    class Register(val parent: Api = Api())
}

object ApiEndPoint {
    const val API_LOGIN = "/api/login"
    const val API_REGISTER_DEVICE = "/api/v3/device"
    fun downloadContentEndpoint(
        deviceId: String,
        templateId: String
    ) = "/api/template/layout/$templateId/$deviceId/false/view"
    fun weatherEndpoint(lat: String, lon: String) =
        "https://api.openweathermap.org/data/2.5/weather?lat=$lat&lon=$lon&APPID=54b5df224b574bb5814c69bf77946e3a"
    fun bandwidthEndpoint() = "/api/v3/device/bandwidth/store"
    fun templateEndpoint(templateId: String) = "/api/template/get/$templateId"
    fun apiSearchTemplateEndpoint() = "/api/templates/publish/search"
    fun registerIotEnpoint() = "/api/v3/device/IotTopic"
    fun mediaAnalyticsEndpoint() = "/api/v3/media/analytics"
    fun captureScreenEnpoint() = "/api/v3/device/screen/store"
    fun campaignCheckEndpoint(deviceId: String) = "/api/campaign/check/$deviceId"
    fun getTemplateWithDownloadWhenIsCampaignEndpoint(templateId: String) = "/api/campaign/content/$templateId"
    fun updateStatusDownloadEndpoint() = "/api/v3/device/device-content-template"
    fun timeServerEndpoint(deviceId: String) = "/api/v3/device/get-time-zone/$deviceId"
    fun checkTemplateVersionEndpoint(deviceId: String) = "/api/version-template-device/$deviceId"
    fun changeTemplateWithDownloadEndpoint(templateId: String) = "/api/template/layout/$templateId/view-windows"
}