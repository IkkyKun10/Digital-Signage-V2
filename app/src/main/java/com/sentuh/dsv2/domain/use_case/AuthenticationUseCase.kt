package com.sentuh.dsv2.domain.use_case

import com.sentuh.dsv2.data.remote.payload.RegisterPayload
import com.sentuh.dsv2.domain.model.FormRegisterDevice
import com.sentuh.dsv2.domain.model.RegisterDomain
import com.sentuh.dsv2.domain.repository.DSignageRepository
import com.sentuh.dsv2.domain.use_case.validate.ValidateHostUrl
import com.sentuh.dsv2.domain.use_case.validate.ValidateInputIdContent
import com.sentuh.dsv2.domain.use_case.validate.ValidateInputIdDevice
import com.sentuh.dsv2.domain.use_case.validate.ValidatePassword
import com.sentuh.dsv2.domain.use_case.validate.ValidateRegistration
import com.sentuh.dsv2.domain.use_case.validate.ValidateUsernameOrEmail
import com.sentuh.dsv2.domain.use_case.validate.ValidateWebSocketUrl
import com.sentuh.dsv2.domain.use_case.validate.ValidationResult
import javax.inject.Inject

/**
 * @author riezky maisyar
 */

class AuthenticationUseCase @Inject constructor (
    private val repository: DSignageRepository,
    private val validateUsername: ValidateUsernameOrEmail,
    private val validatePassword: ValidatePassword,
    private val validateRegistration: ValidateRegistration,
    private val validateHostUrl: ValidateHostUrl,
    private val validateWebSocketUrl: ValidateWebSocketUrl,
    private val validateInputIdDevice: ValidateInputIdDevice,
    private val validateInputIdContent: ValidateInputIdContent
) {

    fun validateUsernameExecute(username: String) : ValidationResult {
        return validateUsername.execute(username)
    }

    fun validatePasswordExecute(password: String) : ValidationResult {
        return validatePassword.execute(password)
    }

    fun validateRegistrationExecute(data: FormRegisterDevice) : ValidationResult {
        return validateRegistration.execute(data)
    }

    fun validateHostUrlExecute(hostUrl: String) : ValidationResult {
        return validateHostUrl.execute(hostUrl)
    }

    fun validateWebSocketUrlExecute(webSocketUrl: String) : ValidationResult {
        return validateWebSocketUrl.execute(webSocketUrl)
    }

    fun validateInputIdDeviceExecute(idDevice: String) : ValidationResult {
        return validateInputIdDevice.execute(idDevice)
    }

    fun validateInputIdContentExecute(idContent: String) : ValidationResult {
        return validateInputIdContent.execute(idContent)
    }

    fun loginUser(hostUrl: String, username: String, password: String) =
        repository.login(hostUrl, username, password)

    fun registerDsPlayer(hostUrl: String, registerPayload: RegisterPayload, token: String) =
        repository.registerDevice(hostUrl, registerPayload, token)

    suspend fun saveConfigRegisterToLocal(registerDomain: RegisterDomain) =
        repository.saveConfigRegisterToLocal(registerDomain)

}