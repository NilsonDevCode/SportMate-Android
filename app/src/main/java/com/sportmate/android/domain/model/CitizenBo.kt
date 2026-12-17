package com.sportmate.android.domain.model

data class CitizenBo(
    val id: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val municipalityId: Long?,
    val localityId: Long?,
    val postalCode: String?,
)
