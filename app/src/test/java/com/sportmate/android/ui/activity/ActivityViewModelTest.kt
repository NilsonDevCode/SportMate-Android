package com.sportmate.android.ui.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.CreationExtras
import com.sportmate.android.domain.model.EventStatus
import com.sportmate.android.domain.model.RegistrationStatus
import com.sportmate.android.domain.usecase.GetEventUseCase
import com.sportmate.android.domain.usecase.GetOwnEventsUseCase
import com.sportmate.android.domain.usecase.GetOwnRegistrationsUseCase
import com.sportmate.android.domain.usecase.GetSportsUseCase
import com.sportmate.android.domain.usecase.SessionUseCase
import com.sportmate.android.ui.activity.state.ActivitySection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class ActivityViewModelTest {
    @Test
    fun activeAndHistoricalEventsAreClassifiedFromServerData() = runTest {
        withModel { model, backend ->
            val own = ActivityTestFixtures.event()
            val past = ActivityTestFixtures.event(2L).copy(startsAt = ActivityTestFixtures.past, status = com.sportmate.android.domain.model.EventStatus.COMPLETED)
            val cancelled = ActivityTestFixtures.event(3L).copy(status = EventStatus.CANCELLED)
            val other = ActivityTestFixtures.event(4L, ActivityTestFixtures.OTHER_ID)
            backend.ownEvents = listOf(own, past, cancelled)
            backend.details[other.id] = other
            backend.registrations = listOf(ActivityTestFixtures.registration(own),
                ActivityTestFixtures.registration(other, 2L, RegistrationStatus.PENDING_RECONFIRMATION))
            model.onRefresh()
            runCurrent()
            assertEquals(listOf(own), model.uiState.value.own.items)
            model.onSectionSelected(ActivitySection.REGISTERED)
            runCurrent()
            assertEquals(listOf(other), model.uiState.value.registrations.items.map { it.event })
            assertEquals(RegistrationStatus.PENDING_RECONFIRMATION, model.uiState.value.registrations.items.single().registration.status)
            model.onSectionSelected(ActivitySection.HISTORY)
            runCurrent()
            assertEquals(listOf(past, cancelled), model.uiState.value.own.items)
            assertEquals(listOf(0), backend.ownPages)
            assertEquals(listOf(0), backend.registrationPages)
        }
    }

    @Test
    fun ownAndRegistrationPaginationAreIndependent() = runTest {
        withModel { model, backend ->
            backend.ownEvents = (1L..21L).map { ActivityTestFixtures.event(it) }
            val others = (100L..110L).map { ActivityTestFixtures.event(it, ActivityTestFixtures.OTHER_ID) }
            others.forEach { backend.details[it.id] = it }
            backend.registrations = others.mapIndexed { index, event -> ActivityTestFixtures.registration(event, index.toLong()) }
            model.onRefresh()
            runCurrent()
            assertEquals(20, model.uiState.value.own.items.size)
            assertTrue(model.uiState.value.own.hasMore)
            model.onLoadMoreOwn()
            model.onLoadMoreOwn()
            runCurrent()
            assertEquals(21, model.uiState.value.own.items.size)
            assertFalse(model.uiState.value.own.hasMore)
            assertEquals(listOf(0, 1), backend.ownPages)
            assertEquals(listOf(0), backend.registrationPages)
            model.onSectionSelected(ActivitySection.REGISTERED)
            runCurrent()
            assertEquals(10, model.uiState.value.registrations.items.size)
            model.onLoadMoreRegistrations()
            runCurrent()
            assertEquals(11, model.uiState.value.registrations.items.size)
            assertFalse(model.uiState.value.registrations.hasMore)
            assertEquals(listOf(0, 1), backend.registrationPages)
        }
    }

    @Test
    fun unavailableEventDoesNotEraseRegistrationHistory() = runTest {
        withModel { model, backend ->
            val missing = ActivityTestFixtures.event(20L, ActivityTestFixtures.OTHER_ID)
            val cancelled = ActivityTestFixtures.registration(missing, status = RegistrationStatus.CANCELLED)
            backend.registrations = listOf(cancelled)
            model.onRefresh()
            model.onSectionSelected(ActivitySection.HISTORY)
            runCurrent()
            val row = model.uiState.value.registrations.items.single()
            assertEquals(cancelled, row.registration)
            assertNull(row.event)
            assertNull(model.uiState.value.registrations.error)
        }
    }

    @Test
    fun refreshingCancelsObsoleteRegistrationDetailReads() = runTest {
        withModel { model, backend ->
            val other = ActivityTestFixtures.event(30L, ActivityTestFixtures.OTHER_ID)
            backend.details[other.id] = other
            backend.registrations = listOf(ActivityTestFixtures.registration(other))
            backend.suspendDetailId = other.id
            model.onRefresh()
            runCurrent()
            backend.suspendDetailId = null
            backend.registrations = emptyList()
            model.onRefresh()
            runCurrent()
            assertTrue(backend.detailCancelled)
            assertTrue(model.uiState.value.registrations.items.isEmpty())
            assertFalse(model.uiState.value.registrations.isLoading)
        }
    }

    private suspend fun TestScope.withModel(block: suspend TestScope.(ActivityViewModel, FakeActivityBackend) -> Unit) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        val backend = FakeActivityBackend()
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
                ActivityViewModel(GetOwnEventsUseCase(backend), GetOwnRegistrationsUseCase(backend), GetEventUseCase(backend),
                    GetSportsUseCase(backend), SessionUseCase(FakeActivitySession())) as T
        }
        val model = ViewModelProvider.create(store, factory)[ActivityViewModel::class]
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.uiState.collect() }
        try {
            runCurrent()
            block(model, backend)
        } finally {
            collector.cancel()
            store.clear()
            runCurrent()
            Dispatchers.resetMain()
        }
    }
}
