package com.sportmate.android.notification

import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.NotificationPageBo
import com.sportmate.android.domain.usecase.GetNotificationsUseCase
import com.sportmate.android.domain.usecase.MarkAllNotificationsReadUseCase
import com.sportmate.android.domain.usecase.MarkNotificationReadUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationUseCaseTest {
    private val repository = FakeNotificationRepository()
    private val get = GetNotificationsUseCase(repository)
    private val mark = MarkNotificationReadUseCase(repository)
    private val markAll = MarkAllNotificationsReadUseCase(get, mark)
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
    fun markAllScansBeyondVisiblePageAndDeduplicatesUnread() = runTest {
        // 52 items across two pages; the fake reflects a shifted offset under concurrent insertion.
        val first = NotificationFixtures.notification()
        val alreadyRead = NotificationFixtures.notification(NotificationFixtures.THIRD, isRead = true)
        val filler = (100..147).map { index ->
            NotificationFixtures.notification("00000000-0000-4000-8000-${index.toString().padStart(12, '0')}", isRead = true)
        }
        val second = NotificationFixtures.notification(NotificationFixtures.SECOND)
        repository.onRead = { _, page, _ ->
            if (page == 0) NotificationPageBo(listOf(first, alreadyRead) + filler, page, 52L, 2L)
            else NotificationPageBo(listOf(first, second), page, 52L, 2L)
        }
        markAll(owner)
        assertEquals(listOf(0, 1), repository.reads.map { it.second })
        assertEquals(listOf(owner to first.id, owner to second.id), repository.writes)
    }

    @Test
    fun scanFailurePreventsAnyWrite() = runTest {
        repository.onRead = { _, page, _ ->
            if (page == 0) NotificationPageBo(NotificationFixtures.firstPage(), page, 51L, 7L)
            else throw NetworkFailure(NetworkFailure.Kind.TIMEOUT)
        }
        assertTrue(runCatching { markAll(owner) }.isFailure)
        assertTrue(repository.writes.isEmpty())
    }

    @Test
    fun failedWriteStopsBatchWithoutAutomaticReplay() = runTest {
        repository.onRead = { _, page, _ -> NotificationPageBo(listOf(
            NotificationFixtures.notification(), NotificationFixtures.notification(NotificationFixtures.SECOND),
        ), page, 2L, 2L) }
        repository.onWrite = { _, _ -> throw NetworkFailure(NetworkFailure.Kind.CONNECTION) }
        assertTrue(runCatching { markAll(owner) }.isFailure)
        assertEquals(listOf(owner to NotificationFixtures.FIRST), repository.writes)
    }

    @Test
    fun emptyInboxDoesNotSendWrites() = runTest {
        markAll(owner)
        assertTrue(repository.writes.isEmpty())
    }
}
