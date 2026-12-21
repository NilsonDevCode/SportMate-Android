package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class UpdateUserProfileRequestDto(
    val firstName: String? = null,
    val lastName: String? = null,
    val residence: UserResidenceRequestDto? = null,
)
