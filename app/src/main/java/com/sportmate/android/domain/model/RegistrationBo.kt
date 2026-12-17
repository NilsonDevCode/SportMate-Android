package com.sportmate.android.domain.model

class RegistrationBo(
    val email: String,
    val password: String,
    val passwordConfirmation: String,
    val firstName: String,
    val lastName: String,
    val municipalityId: Long,
    val localityId: Long?,
    val postalCode: String?,
)
