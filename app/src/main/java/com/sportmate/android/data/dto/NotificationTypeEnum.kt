package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
enum class NotificationTypeEnum {
    EVENT_CHANGED,
    EVENT_CANCELLED,
    PARTICIPANT_EXPELLED,
}
