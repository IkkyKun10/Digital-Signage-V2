package com.sentuh.dsv2.domain.use_case.validate

import dagger.hilt.android.scopes.ViewModelScoped

/**
 * @author riezky maisyar
 */

@ViewModelScoped
class ValidateInputIdContent {

    fun execute(idContent: String): ValidationResult {
        if(idContent.isBlank()) {
            return ValidationResult(
                successfull = false,
                errorMessage = "ID Content tidak boleh kosong"
            )
        }
        return ValidationResult(
            successfull = true
        )
    }
}