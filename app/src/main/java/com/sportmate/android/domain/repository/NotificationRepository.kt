package com.sportmate.android.domain.repository

import com.sportmate.android.domain.model.NotificationFilter
import com.sportmate.android.domain.model.NotificationPageBo

interface NotificationRepository {
    suspend fun getNotifications(ownerId: String, page: Int, size: Int, filter: NotificationFilter = NotificationFilter.ALL): NotificationPageBo
    suspend fun unreadCount(ownerId: String): Long
    suspend fun markAllRead(ownerId: String)
    suspend fun deleteNotification(ownerId: String, notificationId: String)
    suspend fun deleteRead(ownerId: String)
    suspend fun markRead(ownerId: String, notificationId: String)
}
