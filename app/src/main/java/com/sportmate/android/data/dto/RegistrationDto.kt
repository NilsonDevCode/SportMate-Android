package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegistrationDto(
    val id: String,
    val eventId: String,
    val status: RegistrationStatusEnum,
    val registeredAt: String,
    val updatedAt: String,
    val userId: String? = null,
    val reconfirmationRevision: Long? = null,
)
