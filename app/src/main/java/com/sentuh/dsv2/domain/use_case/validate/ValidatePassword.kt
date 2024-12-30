package com.sentuh.dsv2.domain.use_case.validate

import dagger.hilt.android.scopes.ViewModelScoped

/**
 * @author riezky maisyar
 */

@ViewModelScoped
class ValidatePassword {

    fun execute(password: String): ValidationResult {
        if (password.length < 4) {
            return ValidationResult(
                successfull = false,
                errorMessage = "Password harus lebih dari 4 karakter"
            )
        }

        val containLetterAndDigits = password.any { it.isDigit() } &&
                password.any { it.isLetter() }

        if (!containLetterAndDigits) {
            return ValidationResult(
                successfull = false,
                errorMessage = "Password harus mengandung huruf dan angka"
            )
        }

        return ValidationResult(
            successfull = true
        )
    }
}