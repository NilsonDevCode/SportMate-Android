package com.sportmate.android.domain.usecase

import javax.inject.Inject
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

private const val NEXT_PAGE = 1

/** The API has no bulk endpoint. Discover a bounded snapshot before writing. */
class MarkAllNotificationsReadUseCase @Inject constructor(
    private val getNotifications: GetNotificationsUseCase,
    private val markRead: MarkNotificationReadUseCase,
) {
    suspend operator fun invoke(ownerId: String) {
        var page = getNotifications(ownerId)
        val initialTotal = page.totalElements
        val unread = linkedSetOf<String>()
        while (true) {
            currentCoroutineContext().ensureActive()
            page.content.filter { it.isUnread }.mapTo(unread) { it.id }
            val next = page.page.toLong() + NEXT_PAGE
            if (!page.hasMore(NOTIFICATION_PAGE_SIZE) ||
                next * NOTIFICATION_PAGE_SIZE >= initialTotal || next > Int.MAX_VALUE
            ) break
            page = getNotifications(ownerId, next.toInt())
        }
        for (id in unread) {
            currentCoroutineContext().ensureActive()
            markRead(ownerId, id)
        }
    }
}
