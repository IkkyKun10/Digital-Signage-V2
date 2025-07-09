package com.sentuh.dsv2.domain.use_case.validate

import dagger.hilt.android.scopes.ViewModelScoped

/**
 * @author riezky maisyar
 */

@ViewModelScoped
class ValidateInputIdDevice {

    fun execute(idDevice: String): ValidationResult {
        if(idDevice.isBlank()) {
            return ValidationResult(
                successfull = false,
                errorMessage = "ID Device tidak boleh kosong"
            )
        }
        return ValidationResult(
            successfull = true
        )
    }
}