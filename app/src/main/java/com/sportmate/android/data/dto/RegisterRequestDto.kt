package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
class RegisterRequestDto(
    val email: String,
    val password: String,
    val passwordConfirmation: String,
    val firstName: String,
    val lastName: String,
    val municipalityId: Long,
    val localityId: Long? = null,
    val postalCode: String? = null,
)
