package com.sentuh.dsv2.domain.use_case.validate

import dagger.hilt.android.scopes.ViewModelScoped

/**
 * @author riezky maisyar
 */

@ViewModelScoped
class ValidateWebSocketUrl {

    fun execute(webSocketUrl: String): ValidationResult {
        if(webSocketUrl.isBlank()) {
            return ValidationResult(
                successfull = false,
                errorMessage = "URL WebSocket tidak boleh kosong"
            )
        }

        if(!webSocketUrl.startsWith("wss://") and !webSocketUrl.startsWith("ws://")) {
            return ValidationResult(
                successfull = false,
                errorMessage = "URL WebSocket harus diawali dengan wss:// atau ws://"
            )
        }

        return ValidationResult(
            successfull = true
        )
    }
}