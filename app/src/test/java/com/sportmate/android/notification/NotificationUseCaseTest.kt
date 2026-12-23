package com.sportmate.android.notification

import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.NotificationPageBo
import com.sportmate.android.domain.usecase.GetNotificationsUseCase
import com.sportmate.android.domain.usecase.MarkAllNotificationsReadUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationUseCaseTest {
    private val repository = FakeNotificationRepository()
    private val get = GetNotificationsUseCase(repository)
    private val markAll = MarkAllNotificationsReadUseCase(repository)
    private val owner = NotificationFixtures.OWNER

    @Test
    fun validPaginationIsForwarded() = runTest {
        get(owner, 1, 100)
        assertEquals(listOf(Triple(owner, 1, 100)), repository.reads)
    }

    @Test
    fun invalidPaginationNeverReachesRepository() = runTest {
        for ((page, size) in listOf(-1 to 50, 0 to 0, 0 to 101)) {
            assertTrue(runCatching { get(owner, page, size) }.exceptionOrNull() is IllegalArgumentException)
        }
        assertTrue(repository.reads.isEmpty())
    }

    @Test
    fun wrongResponsePageIsRejected() = runTest {
        repository.onRead = { _, _, _ -> NotificationPageBo(emptyList(), 2, 0L, 0L) }
        val error = runCatching { get(owner) }.exceptionOrNull() as NetworkFailure
        assertEquals(NetworkFailure.Kind.SERIALIZATION, error.kind)
    }

    @Test
    fun markAllUsesOneServerOperationWithoutScanningPages() = runTest {
        markAll(owner)
        assertEquals(listOf(owner), repository.bulkWrites)
        assertTrue(repository.reads.isEmpty())
        assertTrue(repository.writes.isEmpty())
    }

    @Test
    fun explicitFilterIsForwarded() = runTest {
        get(owner, filter = com.sportmate.android.domain.model.NotificationFilter.UNREAD)
        assertEquals(listOf(com.sportmate.android.domain.model.NotificationFilter.UNREAD), repository.filters)
    }
}
