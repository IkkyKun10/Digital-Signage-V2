package com.sentuh.dsv2.domain.use_case.validate

data class ValidationResult(
    val successfull: Boolean,
    val errorMessage: String? = null
)
