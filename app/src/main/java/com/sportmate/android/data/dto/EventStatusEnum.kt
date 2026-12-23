package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
enum class EventStatusEnum {
    PUBLISHED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED,
}
