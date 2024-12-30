package com.sentuh.dsv2.domain.use_case.validate

import android.util.Patterns
import dagger.hilt.android.scopes.ViewModelScoped

/**
 * @author riezky maisyar
 */

@ViewModelScoped
class ValidateUsernameOrEmail {

    fun execute(usernameOrEmail: String): ValidationResult {
        if (usernameOrEmail.isBlank()) {
            return ValidationResult(
                successfull = false,
                errorMessage = "Email tidak boleh kosong"
            )
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(usernameOrEmail).matches()) {
            return ValidationResult(
                successfull = false,
                errorMessage = "Isikan format email dengan benar"
            )
        }

        return ValidationResult(
            successfull = true
        )
    }
}

