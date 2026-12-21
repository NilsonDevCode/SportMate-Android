package com.sportmate.android.domain.repository

import com.sportmate.android.domain.model.NotificationPageBo

interface NotificationRepository {
    suspend fun getNotifications(ownerId: String, page: Int, size: Int): NotificationPageBo
    suspend fun markRead(ownerId: String, notificationId: String)
}
