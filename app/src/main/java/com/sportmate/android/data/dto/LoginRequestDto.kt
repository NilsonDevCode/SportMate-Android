package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
class LoginRequestDto(
    val email: String,
    val password: String,
)
