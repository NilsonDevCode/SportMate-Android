package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.repository.NotificationRepository
import javax.inject.Inject

class DeleteNotificationUseCase @Inject constructor(private val repository: NotificationRepository) {
    suspend operator fun invoke(ownerId: String, notificationId: String) = repository.deleteNotification(ownerId, notificationId)
}
