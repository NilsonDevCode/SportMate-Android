package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
enum class RegistrationStatusEnum {
    CONFIRMED,
    CANCELLED,
    PENDING_RECONFIRMATION,
}
