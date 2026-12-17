package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
class UserProfileDto(
    val id: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val role: UserRoleEnum,
    val municipalityId: Long? = null,
    val localityId: Long? = null,
    val postalCode: String? = null,
    val createdAt: String,
    val updatedAt: String,
)
