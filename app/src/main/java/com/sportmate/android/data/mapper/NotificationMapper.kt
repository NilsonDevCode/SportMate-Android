package com.sportmate.android.data.mapper

import com.sportmate.android.data.dto.NotificationDto
import com.sportmate.android.domain.model.NotificationBo
import com.sportmate.android.domain.model.NotificationType
import kotlin.time.Instant

internal fun NotificationDto.toBo(): NotificationBo = NotificationBo(
    id = id,
    eventId = eventId,
    type = NotificationType.valueOf(type.name),
    title = title,
    reason = reason,
    previousStartsAt = Instant.parse(previousStartsAt),
    startsAt = Instant.parse(startsAt),
    eventRevision = eventRevision,
    createdAt = Instant.parse(createdAt),
    navigable = navigable,
    readAt = readAt?.let { Instant.parse(it) },
)
