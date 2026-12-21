package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class NotificationPageDto(
    val content: List<NotificationDto>,
    val page: Int,
    val totalElements: Long,
    val unreadCount: Long,
)
