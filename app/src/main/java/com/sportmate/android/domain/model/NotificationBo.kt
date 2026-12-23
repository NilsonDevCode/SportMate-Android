package com.sportmate.android.domain.model

import kotlin.time.Instant

data class NotificationBo(
    val id: String,
    val eventId: String,
    val type: NotificationType,
    val title: String,
    val reason: String,
    val previousStartsAt: Instant,
    val startsAt: Instant,
    val eventRevision: Long,
    val createdAt: Instant,
    val navigable: Boolean,
    val readAt: Instant? = null,
) {
    val isUnread: Boolean get() = readAt == null
}
