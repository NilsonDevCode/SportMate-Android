package com.sportmate.android.notification

import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.NotificationBo
import com.sportmate.android.domain.model.NotificationType
import kotlin.time.Instant

internal object NotificationFixtures {
    const val OWNER = "00000000-0000-4000-8000-000000000001"
    const val OTHER_OWNER = "00000000-0000-4000-8000-000000000002"
    const val FIRST = "00000000-0000-4000-8000-000000000010"
    const val SECOND = "00000000-0000-4000-8000-000000000011"
    const val THIRD = "00000000-0000-4000-8000-000000000012"
    const val EVENT = "00000000-0000-4000-8000-000000000020"
    const val PREVIOUS = "2027-01-15T10:00:00Z"
    const val START = "2027-01-16T10:00:00Z"
    const val CREATED = "2026-12-20T08:00:00Z"
    const val READ = "2026-12-20T09:00:00Z"
    val citizen = CitizenBo(OWNER, "Alex", "Example", "citizen@example.test", 1L, 2L, null)
    val other = citizen.copy(id = OTHER_OWNER, email = "other@example.test")
    fun notification(id: String = FIRST, isRead: Boolean = false) = NotificationBo(
        id, EVENT, NotificationType.EVENT_CHANGED, "Training", "Weather", Instant.parse(PREVIOUS),
        Instant.parse(START), 2L, Instant.parse(CREATED), true, if (isRead) Instant.parse(READ) else null,
    )

    fun firstPage(firstRead: Boolean = false): List<NotificationBo> =
        listOf(notification(isRead = firstRead)) + (100..148).map { index ->
            notification(
                id = "00000000-0000-4000-8000-${index.toString().padStart(12, '0')}",
                isRead = index !in 100..104,
            )
        }
}
