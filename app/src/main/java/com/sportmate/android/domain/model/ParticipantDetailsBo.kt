package com.sportmate.android.domain.model

data class ParticipantDetailsBo(
    val registrationId: String,
    val firstName: String,
    val lastName: String,
    val status: RegistrationStatus,
    val canExpel: Boolean,
    val municipalityName: String? = null,
    val localityName: String? = null,
)
