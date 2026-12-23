package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class ParticipantDetailsDto(
    val registrationId: String,
    val firstName: String,
    val lastName: String,
    val status: RegistrationStatusEnum,
    val canExpel: Boolean,
    val municipalityName: String? = null,
    val localityName: String? = null,
)
