package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class ApiErrorDto(
    val status: Int,
    val code: String,
    val message: String,
    val invalidFields: List<String>,
)
