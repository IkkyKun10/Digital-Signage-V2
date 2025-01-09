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