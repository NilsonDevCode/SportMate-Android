package com.sportmate.android.notification

import com.sportmate.android.domain.model.NotificationPageBo
import com.sportmate.android.domain.repository.NotificationRepository

internal class FakeNotificationRepository : NotificationRepository {
    val reads = mutableListOf<Triple<String, Int, Int>>()
    val writes = mutableListOf<Pair<String, String>>()
    var onRead: suspend (String, Int, Int) -> NotificationPageBo = { _, page, _ ->
        NotificationPageBo(emptyList(), page, 0L, 0L)
    }
    var onWrite: suspend (String, String) -> Unit = { _, _ -> }

    override suspend fun getNotifications(ownerId: String, page: Int, size: Int): NotificationPageBo {
        reads.add(Triple(ownerId, page, size))
        return onRead(ownerId, page, size)
    }

    override suspend fun markRead(ownerId: String, notificationId: String) {
        writes.add(ownerId to notificationId)
        onWrite(ownerId, notificationId)
    }
}
