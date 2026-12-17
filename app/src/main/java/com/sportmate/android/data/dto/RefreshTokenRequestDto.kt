package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
class RefreshTokenRequestDto(
    val refreshToken: String,
)
