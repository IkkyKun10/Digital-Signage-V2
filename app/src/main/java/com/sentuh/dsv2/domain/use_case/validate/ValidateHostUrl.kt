package com.sentuh.dsv2.domain.use_case.validate

import dagger.hilt.android.scopes.ViewModelScoped

/**
 * @author riezky maisyar
 */

@ViewModelScoped
class ValidateHostUrl {

    fun execute(hostUrl: String): ValidationResult {
        if(hostUrl.isBlank()) {
            return ValidationResult(
                successfull = false,
                errorMessage = "URL Host tidak boleh kosong"
            )
        }

        if(!hostUrl.startsWith("https://")) {
            return ValidationResult(
                successfull = false,
                errorMessage = "URL Host harus diawali dengan https://"
            )
        }

        return ValidationResult(
            successfull = true
        )
    }
}