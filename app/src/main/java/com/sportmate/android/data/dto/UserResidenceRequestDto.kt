package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserResidenceRequestDto(
    val municipalityId: Long,
    val localityId: Long? = null,
    val postalCode: String? = null,
)
