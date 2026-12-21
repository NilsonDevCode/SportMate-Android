package com.sportmate.android.domain.model

import kotlin.time.Instant

data class EventRegistrationBo(
    val id: String,
    val eventId: String,
    val status: RegistrationStatus,
    val registeredAt: Instant,
    val updatedAt: Instant,
    val userId: String? = null,
    val reconfirmationRevision: Long? = null,
)
