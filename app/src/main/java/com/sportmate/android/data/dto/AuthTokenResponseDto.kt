package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
class AuthTokenResponseDto(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val accessTokenExpiresAt: String,
    val refreshTokenExpiresAt: String,
)
