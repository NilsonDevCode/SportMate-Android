package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.repository.NotificationRepository
import javax.inject.Inject

class MarkAllNotificationsReadUseCase @Inject constructor(private val repository: NotificationRepository) {
    suspend operator fun invoke(ownerId: String) = repository.markAllRead(ownerId)
}
