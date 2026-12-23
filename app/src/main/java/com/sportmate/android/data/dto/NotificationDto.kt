package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class NotificationDto(
    val id: String,
    val eventId: String,
    val type: NotificationTypeEnum,
    val title: String,
    val reason: String,
    val previousStartsAt: String,
    val startsAt: String,
    val eventRevision: Long,
    val createdAt: String,
    val navigable: Boolean,
    val readAt: String? = null,
)
