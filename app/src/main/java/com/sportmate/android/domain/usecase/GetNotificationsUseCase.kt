package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.NotificationFilter
import com.sportmate.android.domain.model.NotificationPageBo
import com.sportmate.android.domain.repository.NotificationRepository
import javax.inject.Inject

internal const val NOTIFICATION_PAGE_SIZE = 50
internal const val NOTIFICATION_FIRST_PAGE = 0
private const val MIN_PAGE_SIZE = 1
private const val MAX_PAGE_SIZE = 100
private const val NO_ELEMENTS = 0L

class GetNotificationsUseCase @Inject constructor(private val repository: NotificationRepository) {
    suspend operator fun invoke(
        ownerId: String,
        page: Int = NOTIFICATION_FIRST_PAGE,
        size: Int = NOTIFICATION_PAGE_SIZE,
        filter: NotificationFilter = NotificationFilter.ALL,
    ): NotificationPageBo {
        require(page >= NOTIFICATION_FIRST_PAGE)
        require(size in MIN_PAGE_SIZE..MAX_PAGE_SIZE)
        val result = repository.getNotifications(ownerId, page, size, filter)
        if (result.page != page || result.totalElements < NO_ELEMENTS || result.unreadCount < NO_ELEMENTS) {
            throw NetworkFailure(NetworkFailure.Kind.SERIALIZATION)
        }
        return result
    }
}
