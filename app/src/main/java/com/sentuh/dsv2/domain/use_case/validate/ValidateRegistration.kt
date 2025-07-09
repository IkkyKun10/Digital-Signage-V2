package com.sentuh.dsv2.domain.use_case.validate

import com.sentuh.dsv2.domain.model.FormRegisterDevice
import dagger.hilt.android.scopes.ViewModelScoped

/**
 * @author riezky maisyar
 */

@ViewModelScoped
class ValidateRegistration {

    fun execute(data: FormRegisterDevice) : ValidationResult {
        when {
            data.deviceName.isBlank() -> {
                return ValidationResult(
                    successfull = false,
                    errorMessage = "Device name tidak boleh kosong"
                )
            }
            data.serialNumber.isBlank() -> {
                return ValidationResult(
                    successfull = false,
                    errorMessage = "Serial number tidak boleh kosong"
                )
            }
            else -> {
                return ValidationResult(
                    successfull = true
                )
            }
        }
    }
}