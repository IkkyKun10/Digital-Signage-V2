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
    fun apiEndpointDownloadContent(
        idDevice: String,
        idContent: String
    ) = "/api/template/layout/$idContent/$idDevice/false/view"
}