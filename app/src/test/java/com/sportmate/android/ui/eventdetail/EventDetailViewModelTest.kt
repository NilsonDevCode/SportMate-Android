package com.sportmate.android.ui.eventdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.CreationExtras
import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventFilterBo
import com.sportmate.android.domain.model.EventLocationBo
import com.sportmate.android.domain.model.EventOrganizerType
import com.sportmate.android.domain.model.EventPageBo
import com.sportmate.android.domain.model.EventRegistrationBo
import com.sportmate.android.domain.model.EventStatus
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.OwnRegistrationPageBo
import com.sportmate.android.domain.model.RegistrationBo
import com.sportmate.android.domain.model.RegistrationStatus
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.domain.model.SportBo
import com.sportmate.android.domain.repository.AuthRepository
import com.sportmate.android.domain.repository.EventRepository
import com.sportmate.android.domain.repository.RegistrationRepository
import com.sportmate.android.domain.repository.SportRepository
import com.sportmate.android.domain.usecase.CancelRegistrationUseCase
import com.sportmate.android.domain.usecase.GetEventUseCase
import com.sportmate.android.domain.usecase.GetOwnRegistrationsUseCase
import com.sportmate.android.domain.usecase.GetSportsUseCase
import com.sportmate.android.domain.usecase.ReconfirmRegistrationUseCase
import com.sportmate.android.domain.usecase.RegisterForEventUseCase
import com.sportmate.android.domain.usecase.SessionUseCase
import com.sportmate.android.ui.eventdetail.state.EventDetailAction
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
class EventDetailViewModelTest {
    @Test
    fun detailFindsRegistrationOnLaterPage() = runTest {
        withModel { model, backend, _ ->
            backend.registration = registration(RegistrationStatus.CONFIRMED)
            backend.secondPage = true
            model.onEventChanged(EVENT_ID)
            runCurrent()
            assertEquals(listOf(0, 1), backend.pages)
            assertEquals(RegistrationStatus.CONFIRMED, model.uiState.value.registration?.status)
            assertFalse(model.uiState.value.canRegister)
        }
    }

    @Test
    fun registerOnceAndReadAuthoritativePlaces() = runTest {
        withModel { model, backend, _ ->
            model.onEventChanged(EVENT_ID)
            runCurrent()
            assertTrue(model.uiState.value.canRegister)
            model.onRegister()
            model.onRegister()
            runCurrent()
            assertEquals(1, backend.writes)
            assertEquals(2, backend.reads)
            assertEquals(4L, model.uiState.value.event?.availablePlaces)
            assertEquals(EventDetailAction.REGISTER, model.uiState.value.completedAction)
        }
    }

    @Test
    fun cancellationRefreshesRegistrationAndPlaces() = runTest {
        withModel { model, backend, _ ->
            backend.registration = registration(RegistrationStatus.CONFIRMED)
            backend.event = backend.event.copy(occupiedPlaces = 6, availablePlaces = 4)
            model.onEventChanged(EVENT_ID)
            runCurrent()
            model.onCancelRegistration()
            runCurrent()
            assertEquals(RegistrationStatus.CANCELLED, model.uiState.value.registration?.status)
            assertEquals(5L, model.uiState.value.event?.availablePlaces)
            assertEquals(1, backend.writes)
        }
    }

    @Test
    fun reconfirmationForwardsServerRevision() = runTest {
        withModel { model, backend, _ ->
            backend.registration = registration(RegistrationStatus.PENDING_RECONFIRMATION).copy(reconfirmationRevision = 3L)
            model.onEventChanged(EVENT_ID)
            runCurrent()
            assertTrue(model.uiState.value.canReconfirm)
            model.onReconfirm()
            runCurrent()
            assertEquals(3L, backend.revision)
            assertEquals(RegistrationStatus.CONFIRMED, model.uiState.value.registration?.status)
        }
    }

    @Test
    fun conflictIsNotReplayedAndDetailIsRefreshed() = runTest {
        withModel { model, backend, _ ->
            backend.failWrite = true
            model.onEventChanged(EVENT_ID)
            runCurrent()
            model.onRegister()
            runCurrent()
            assertEquals(1, backend.writes)
            assertEquals(2, backend.reads)
            assertEquals(NetworkFailure.Kind.CONFLICT, model.uiState.value.actionError)
            assertNull(model.uiState.value.completedAction)
        }
    }

    @Test
    fun fullEventDisallowsRegistration() = runTest {
        withModel { model, backend, _ ->
            backend.event = backend.event.copy(occupiedPlaces = 10, availablePlaces = 0)
            model.onEventChanged(EVENT_ID)
            runCurrent()
            model.onRegister()
            runCurrent()
            assertEquals(0, backend.writes)
            assertFalse(model.uiState.value.canRegister)
        }
    }

    @Test
    fun logoutHidesDetailAndPreventsWrite() = runTest {
        withModel { model, backend, auth ->
            model.onEventChanged(EVENT_ID)
            runCurrent()
            auth.logout()
            runCurrent()
            model.onRegister()
            runCurrent()
            assertNull(model.uiState.value.event)
            assertEquals(0, backend.writes)
        }
    }

    @Test
    fun changingEventCancelsPreviousRead() = runTest {
        withModel { model, backend, _ ->
            backend.suspendFirst = true
            model.onEventChanged(EVENT_ID)
            runCurrent()
            model.onEventChanged(OTHER_ID)
            runCurrent()
            assertTrue(backend.cancelled)
            assertEquals(OTHER_ID, model.uiState.value.event?.id)
        }
    }

    private suspend fun TestScope.withModel(block: suspend TestScope.(EventDetailViewModel, FakeBackend, FakeAuth) -> Unit) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        val backend = FakeBackend()
        val auth = FakeAuth()
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
                EventDetailViewModel(
                    GetEventUseCase(backend), GetSportsUseCase(backend), GetOwnRegistrationsUseCase(backend),
                    RegisterForEventUseCase(backend), CancelRegistrationUseCase(backend),
                    ReconfirmRegistrationUseCase(backend), SessionUseCase(auth),
                ) as T
        }
        val model = ViewModelProvider.create(store, factory)[EventDetailViewModel::class]
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.uiState.collect() }
        try {
            block(model, backend, auth)
        } finally {
            collector.cancel()
            store.clear()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    private class FakeAuth : AuthRepository {
        override val session = MutableStateFlow<SessionState>(SessionState.Authenticated(
            CitizenBo(CITIZEN_ID, "Alex", "Example", "alex@example.test", 2L, 3L, null),
        ))
        override suspend fun restoreSession() = Unit
        override suspend fun revalidateIfExpired() = Unit
        override suspend fun login(email: String, password: String) = error("Not used")
        override suspend fun register(registration: RegistrationBo) = error("Not used")
        override suspend fun logout() { session.value = SessionState.Unauthenticated() }
        override fun acknowledgeNotice() = Unit
    }

    private class FakeBackend : EventRepository, RegistrationRepository, SportRepository {
        var event = EventBo(
            EVENT_ID, EventOrganizerType.MUNICIPAL, "Municipality", 1L, 2L, 3L,
            EventLocationBo("Elche", "Elche", "Europe/Madrid"), "Sport event", "Open event",
            "https://www.google.com/maps", 10, 5L, 5L, Instant.parse("2099-01-01T10:00:00Z"),
            Instant.parse("2099-01-01T11:00:00Z"), EventStatus.PUBLISHED, 3L, townHallId = OTHER_ID,
        )
        var registration: EventRegistrationBo? = null
        var secondPage = false
        var failWrite = false
        var suspendFirst = false
        var cancelled = false
        var writes = 0
        var reads = 0
        var revision: Long? = null
        val pages = mutableListOf<Int>()
        override suspend fun getEvents(filters: EventFilterBo, page: Int, size: Int): EventPageBo = error("Not used")
        override suspend fun getEvent(eventId: String): EventBo {
            reads++
            if (suspendFirst && eventId == EVENT_ID) {
                try { awaitCancellation() } finally { cancelled = true }
            }
            return event.copy(id = eventId)
        }
        override suspend fun getSports(): List<SportBo> = emptyList()
        override suspend fun getOwnRegistrations(page: Int, size: Int): OwnRegistrationPageBo {
            pages.add(page)
            if (secondPage && page == 0) {
                val items = List(size) { index -> registration(RegistrationStatus.CONFIRMED).copy(
                    id = java.util.UUID(0L, index.toLong() + 10L).toString(),
                    eventId = java.util.UUID(1L, index.toLong() + 10L).toString(),
                ) }
                return OwnRegistrationPageBo(items, page, 2, size.toLong() + 1L)
            }
            val items = listOfNotNull(registration)
            return OwnRegistrationPageBo(items, page, if (secondPage) 2 else 1,
                if (secondPage) size.toLong() + items.size else items.size.toLong())
        }
        override suspend fun register(eventId: String): EventRegistrationBo {
            writes++
            if (failWrite) throw NetworkFailure(NetworkFailure.Kind.CONFLICT)
            val result = registration(RegistrationStatus.CONFIRMED)
            registration = result
            event = event.copy(occupiedPlaces = 6, availablePlaces = 4)
            return result
        }
        override suspend fun cancel(eventId: String) {
            writes++
            registration = registration(RegistrationStatus.CANCELLED)
            event = event.copy(occupiedPlaces = 5, availablePlaces = 5)
        }
        override suspend fun reconfirm(eventId: String, revision: Long): EventRegistrationBo {
            writes++
            this.revision = revision
            val result = registration(RegistrationStatus.CONFIRMED)
            registration = result
            return result
        }
    }

    companion object {
        private const val EVENT_ID = "00000000-0000-0000-0000-000000000002"
        private const val OTHER_ID = "00000000-0000-0000-0000-000000000003"
        private const val CITIZEN_ID = "00000000-0000-0000-0000-000000000004"
        private fun registration(status: RegistrationStatus) = EventRegistrationBo(
            "00000000-0000-0000-0000-000000000001", EVENT_ID, status,
            Instant.parse("2026-12-01T10:00:00Z"), Instant.parse("2026-12-02T10:00:00Z"), CITIZEN_ID,
        )
    }
}
