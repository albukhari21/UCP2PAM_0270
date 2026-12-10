package com.example.ternakku.data.model

data class ValidationErrorItem(
    val msg: String? = null,
    val path: String? = null
)

data class ApiErrorResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val errors: List<ValidationErrorItem>? = null
)
