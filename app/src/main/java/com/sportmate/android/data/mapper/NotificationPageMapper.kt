package com.sportmate.android.data.mapper

import com.sportmate.android.data.dto.NotificationPageDto
import com.sportmate.android.domain.model.NotificationPageBo

internal fun NotificationPageDto.toBo(): NotificationPageBo = NotificationPageBo(
    content = content.map { it.toBo() },
    page = page,
    totalElements = totalElements,
    unreadCount = unreadCount,
)
