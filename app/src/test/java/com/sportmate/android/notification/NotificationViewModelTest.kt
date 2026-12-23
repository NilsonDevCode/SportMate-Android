package com.sportmate.android.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.CreationExtras
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.NotificationPageBo
import com.sportmate.android.domain.model.RegistrationBo
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.domain.repository.AuthRepository
import com.sportmate.android.domain.usecase.GetNotificationsUseCase
import com.sportmate.android.domain.usecase.MarkAllNotificationsReadUseCase
import com.sportmate.android.domain.usecase.MarkNotificationReadUseCase
import com.sportmate.android.domain.usecase.SessionUseCase
import com.sportmate.android.ui.notifications.NotificationsViewModel
import com.sportmate.android.ui.notifications.state.NotificationAction
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationViewModelTest {
    @Test
    fun initialSnapshotUsesBackendCountInsteadOfCountingLoadedItems() = runTest {
        withModel { model, repository, _ ->
            assertEquals(7L, model.uiState.value.unreadCount)
            assertEquals(50, model.uiState.value.notifications.size)
            assertEquals(6, model.uiState.value.notifications.count { it.isUnread })
            assertEquals(1, repository.reads.size)
        }
    }

    @Test
    fun repeatedTapPerformsOneWriteAndWaitsForServerConfirmation() = runTest {
        withModel { model, repository, _ ->
            val gate = CompletableDeferred<Unit>()
            repository.onWrite = { _, _ -> gate.await() }
            model.onAction(NotificationAction.MarkRead(NotificationFixtures.FIRST))
            model.onAction(NotificationAction.MarkRead(NotificationFixtures.FIRST))
            runCurrent()
            assertEquals(1, repository.writes.size)
            assertEquals(7L, model.uiState.value.unreadCount)
            assertFalse(model.uiState.value.canMutate)
            repository.onRead = { _, page, _ -> NotificationPageBo(
                NotificationFixtures.firstPage(firstRead = true), page, 51L, 6L,
            ) }
            gate.complete(Unit)
            runCurrent()
            assertEquals(6L, model.uiState.value.unreadCount)
            assertFalse(model.uiState.value.notifications.first { it.id == NotificationFixtures.FIRST }.isUnread)
        }
    }

    @Test
    fun uncertainMutationRequiresReadBeforeAnyNewWrite() = runTest {
        withModel { model, repository, _ ->
            repository.onWrite = { _, _ -> throw NetworkFailure(NetworkFailure.Kind.TIMEOUT) }
            model.onAction(NotificationAction.MarkRead(NotificationFixtures.FIRST))
            runCurrent()
            assertTrue(model.uiState.value.requiresRefresh)
            assertNull(model.uiState.value.unreadCount)
            model.onAction(NotificationAction.MarkAllRead)
            model.onAction(NotificationAction.MarkRead(NotificationFixtures.FIRST))
            runCurrent()
            assertEquals(1, repository.writes.size)
            model.onAction(NotificationAction.Refresh)
            runCurrent()
            assertFalse(model.uiState.value.requiresRefresh)
            assertEquals(1, repository.writes.size)
        }
    }

    @Test
    fun accountSwitchDiscardsPreviousInboxAndCancelsInFlightRead() = runTest {
        withModel { model, repository, auth ->
            var cancelled = false
            repository.onRead = { owner, page, _ ->
                if (owner == NotificationFixtures.OWNER) {
                    try { awaitCancellation() } finally { cancelled = true }
                } else NotificationPageBo(listOf(NotificationFixtures.notification(NotificationFixtures.SECOND)), page, 1L, 1L)
            }
            model.onAction(NotificationAction.Refresh)
            runCurrent()
            auth.session.value = SessionState.Authenticated(NotificationFixtures.other)
            runCurrent()
            assertTrue(cancelled)
            assertEquals(NotificationFixtures.OTHER_OWNER, model.uiState.value.ownerId)
            assertEquals(listOf(NotificationFixtures.SECOND), model.uiState.value.notifications.map { it.id })
            assertEquals(1L, model.uiState.value.unreadCount)
        }
    }

    @Test
    fun logoutClearsStateAndDisablesAllActions() = runTest {
        withModel { model, repository, auth ->
            auth.session.value = SessionState.Unauthenticated()
            runCurrent()
            assertTrue(model.uiState.value.notifications.isEmpty())
            assertNull(model.uiState.value.unreadCount)
            model.onAction(NotificationAction.MarkRead(NotificationFixtures.FIRST))
            model.onAction(NotificationAction.Refresh)
            runCurrent()
            assertEquals(1, repository.reads.size)
            assertTrue(repository.writes.isEmpty())
        }
    }

    @Test
    fun profileUpdateDoesNotReloadOrClearSameAccount() = runTest {
        withModel { model, repository, auth ->
            auth.session.value = SessionState.Authenticated(NotificationFixtures.citizen.copy(firstName = "Updated"))
            runCurrent()
            assertEquals(1, repository.reads.size)
            assertEquals(7L, model.uiState.value.unreadCount)
        }
    }

    @Test
    fun paginationDeduplicatesAndUsesLatestGlobalCount() = runTest {
        withModel { model, repository, _ ->
            repository.onRead = { _, page, _ -> NotificationPageBo(listOf(
                NotificationFixtures.notification(isRead = true), NotificationFixtures.notification(NotificationFixtures.SECOND),
            ), page, 52L, 6L) }
            model.onAction(NotificationAction.LoadMore)
            runCurrent()
            assertEquals(listOf(0, 1), repository.reads.map { it.second })
            assertEquals(51, model.uiState.value.notifications.size)
            assertFalse(model.uiState.value.notifications.first { it.id == NotificationFixtures.FIRST }.isUnread)
            assertEquals(6L, model.uiState.value.unreadCount)
            assertFalse(model.uiState.value.hasMore)
        }
    }

    @Test
    fun serverRetryAfterBlocksRefreshAndWritesUntilDelayExpires() = runTest {
        withModel { model, repository, _ ->
            repository.onRead = { _, _, _ -> throw NetworkFailure(NetworkFailure.Kind.THROTTLED, retryAfterMillis = 1_000L) }
            model.onAction(NotificationAction.Refresh)
            runCurrent()
            assertTrue(model.uiState.value.isRetryBlocked)
            model.onAction(NotificationAction.Refresh)
            runCurrent()
            assertEquals(2, repository.reads.size)
            advanceTimeBy(1_000L)
            runCurrent()
            assertFalse(model.uiState.value.isRetryBlocked)
            assertTrue(model.uiState.value.canRefresh)
            assertEquals(2, repository.reads.size)
        }
    }

    @Test
    fun markingAllRefreshesAuthoritativeCountIncludingNewArrivals() = runTest {
        withModel(initial = NotificationPageBo(listOf(NotificationFixtures.notification()), 0, 1L, 1L)) { model, repository, _ ->
            repository.onWrite = { _, _ -> repository.onRead = { _, page, _ -> NotificationPageBo(listOf(
                NotificationFixtures.notification(isRead = true), NotificationFixtures.notification(NotificationFixtures.SECOND),
            ), page, 2L, 1L) } }
            model.onAction(NotificationAction.MarkAllRead)
            runCurrent()
            assertEquals(listOf(NotificationFixtures.OWNER), repository.bulkWrites)
            assertEquals(1L, model.uiState.value.unreadCount)
            assertTrue(model.uiState.value.notifications.any { it.id == NotificationFixtures.SECOND && it.isUnread })
        }
    }

    @Test
    fun accountSwitchCancelsBulkOperationAndClearsPreviousInbox() = runTest {
        val initial = NotificationPageBo(listOf(
            NotificationFixtures.notification(), NotificationFixtures.notification(NotificationFixtures.SECOND),
        ), 0, 2L, 2L)
        withModel(initial = initial) { model, repository, auth ->
            var cancelled = false
            repository.onWrite = { _, _ ->
                try { awaitCancellation() } finally { cancelled = true }
            }
            model.onAction(NotificationAction.MarkAllRead)
            runCurrent()
            assertEquals(listOf(NotificationFixtures.OWNER), repository.bulkWrites)
            repository.onRead = { _, page, _ -> NotificationPageBo(emptyList(), page, 0L, 0L) }
            auth.session.value = SessionState.Authenticated(NotificationFixtures.other)
            runCurrent()
            assertTrue(cancelled)
            assertEquals(1, repository.bulkWrites.size)
            assertEquals(NotificationFixtures.OTHER_OWNER, model.uiState.value.ownerId)
            assertEquals(0L, model.uiState.value.unreadCount)
        }
    }

    private suspend fun TestScope.withModel(
        initial: NotificationPageBo = NotificationPageBo(NotificationFixtures.firstPage(), 0, 51L, 7L),
        block: suspend TestScope.(NotificationsViewModel, FakeNotificationRepository, FakeAuth) -> Unit,
    ) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        val auth = FakeAuth()
        val repository = FakeNotificationRepository()
        repository.onRead = { _, page, _ -> initial.copy(page = page) }
        val get = GetNotificationsUseCase(repository)
        val mark = MarkNotificationReadUseCase(repository)
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
                NotificationsViewModel(SessionUseCase(auth), get, mark, MarkAllNotificationsReadUseCase(repository), com.sportmate.android.domain.usecase.DeleteNotificationUseCase(repository), com.sportmate.android.domain.usecase.DeleteReadNotificationsUseCase(repository)) as T
        }
        val model = ViewModelProvider.create(store, factory)[NotificationsViewModel::class]
        try {
            runCurrent()
            block(model, repository, auth)
        } finally {
            store.clear()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    private class FakeAuth : AuthRepository {
        override val session = MutableStateFlow<SessionState>(SessionState.Authenticated(NotificationFixtures.citizen))
        override suspend fun restoreSession() = Unit
        override suspend fun revalidateIfExpired() = Unit
        override suspend fun login(email: String, password: String) = Unit
        override suspend fun register(registration: RegistrationBo) = Unit
        override suspend fun logout() { session.value = SessionState.Unauthenticated() }
        override fun acknowledgeNotice() = Unit
    }
}
