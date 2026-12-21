package com.sportmate.android.ui.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.CreationExtras
import com.sportmate.android.R
import com.sportmate.android.domain.model.CreationAttempt
import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventCreationBo
import com.sportmate.android.domain.model.LocationSearchBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SportBo
import com.sportmate.android.domain.repository.EventCreationRepository
import com.sportmate.android.domain.repository.GeographyRepository
import com.sportmate.android.domain.repository.SportRepository
import com.sportmate.android.domain.usecase.CreateEventUseCase
import com.sportmate.android.domain.usecase.GetSportsUseCase
import com.sportmate.android.domain.usecase.SearchLocationsUseCase
import com.sportmate.android.ui.eventform.toBo
import kotlinx.coroutines.CompletableDeferred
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
class CreateEventViewModelTest {
    @Test
    fun invalidFormNeverCallsPublication() = runTest {
        withModel { model, backend ->
            model.onSubmit()
            runCurrent()
            assertTrue(backend.writes.isEmpty())
            assertEquals(R.string.create_invalid_title, model.uiState.value.submission.validationError)
        }
    }

    @Test
    fun duplicateSubmitWhilePendingAndAfterSuccessDoesNotReplay() = runTest {
        withModel { model, backend ->
            val form = CreateEventTestFixtures.form
            backend.release = CompletableDeferred()
            model.onFormChanged(form)
            model.onLocationSelected(CreateEventTestFixtures.location)
            model.onSubmit()
            model.onSubmit()
            runCurrent()
            assertEquals(listOf(form.toBo()), backend.writes)
            assertTrue(model.uiState.value.submission.isSubmitting)
            assertFalse(model.uiState.value.canSubmit)
            backend.release?.complete(Unit)
            runCurrent()
            val created = model.uiState.value.submission.createdEvent
            assertEquals(CreateEventTestFixtures.published(form.toBo()), created)
            assertEquals(1L, created?.occupiedPlaces)
            assertEquals(9L, created?.availablePlaces)
            model.onSubmit()
            runCurrent()
            assertEquals(1, backend.writes.size)
        }
    }

    @Test
    fun timeoutRequiresExplicitAcknowledgementAndNeverAutomaticallyReplays() = runTest {
        withModel { model, backend ->
            backend.failure = NetworkFailure(NetworkFailure.Kind.TIMEOUT)
            model.onFormChanged(CreateEventTestFixtures.form)
            model.onLocationSelected(CreateEventTestFixtures.location)
            model.onSubmit()
            runCurrent()
            assertTrue(model.uiState.value.submission.outcomeUncertain)
            assertFalse(model.uiState.value.canSubmit)
            model.onSubmit()
            runCurrent()
            assertEquals(1, backend.writes.size)
            model.onAcknowledgeUncertainOutcome()
            runCurrent()
            assertTrue(model.uiState.value.canSubmit)
            assertEquals(1, backend.writes.size)
        }
    }

    @Test
    fun explicitBackendValidationFailureIsNotReportedAsSuccess() = runTest {
        withModel { model, backend ->
            backend.failure = NetworkFailure(NetworkFailure.Kind.VALIDATION, status = 400)
            model.onFormChanged(CreateEventTestFixtures.form)
            model.onLocationSelected(CreateEventTestFixtures.location)
            model.onSubmit()
            runCurrent()
            val state = model.uiState.value
            assertEquals(NetworkFailure.Kind.VALIDATION, state.submission.error)
            assertNull(state.submission.createdEvent)
            assertFalse(state.submission.outcomeUncertain)
            assertEquals(1, backend.writes.size)
        }
    }

    @Test
    fun changingLocationCancelsObsoleteSearch() = runTest {
        withModel { model, backend ->
            model.onFormChanged(CreateEventTestFixtures.form.copy(locationQuery = "Old query"))
            model.onSearchLocations()
            runCurrent()
            model.onFormChanged(CreateEventTestFixtures.form.copy(locationQuery = "Elche"))
            model.onSearchLocations()
            runCurrent()
            assertTrue(backend.oldSearchCancelled)
            assertEquals(listOf("Old query", "Elche"), backend.queries)
            assertEquals(listOf(CreateEventTestFixtures.location), model.uiState.value.locations?.results)
            assertFalse(model.uiState.value.isSearchingLocations)
        }
    }

    @Test
    fun successfulPublicationCanStartNewEmptyFormWithoutAnotherWrite() = runTest {
        withModel { model, backend ->
            model.onFormChanged(CreateEventTestFixtures.form)
            model.onLocationSelected(CreateEventTestFixtures.location)
            model.onSubmit()
            runCurrent()
            model.onStartAnotherEvent()
            runCurrent()
            assertTrue(model.uiState.value.form.title.isEmpty())
            assertNull(model.uiState.value.submission.createdEvent)
            assertEquals(1, backend.writes.size)
        }
    }

    @Test
    fun restoredUncertainAttemptBlocksCreationUntilAcknowledged() = runTest {
        withModel { model, backend ->
            backend.creationAttempt.value = CreationAttempt.UNCERTAIN
            runCurrent()
            assertTrue(model.uiState.value.submission.outcomeUncertain)
            model.onSubmit()
            runCurrent()
            assertTrue(backend.writes.isEmpty())
            model.onAcknowledgeUncertainOutcome()
            runCurrent()
            assertFalse(model.uiState.value.submission.outcomeUncertain)
        }
    }

    private suspend fun TestScope.withModel(block: suspend TestScope.(CreateEventViewModel, FakeBackend) -> Unit) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        val backend = FakeBackend()
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
                CreateEventViewModel(CreateEventUseCase(backend), GetSportsUseCase(backend), SearchLocationsUseCase(backend)) as T
        }
        val model = ViewModelProvider.create(store, factory)[CreateEventViewModel::class]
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

    private class FakeBackend : EventCreationRepository, SportRepository, GeographyRepository {
        override val creationAttempt = MutableStateFlow(CreationAttempt.IDLE)
        override fun acknowledgeCreationOutcome() { creationAttempt.value = CreationAttempt.IDLE }
        val writes = mutableListOf<EventCreationBo>()
        val queries = mutableListOf<String>()
        var release: CompletableDeferred<Unit>? = null
        var failure: NetworkFailure? = null
        var oldSearchCancelled = false

        override suspend fun getSports(): List<SportBo> = listOf(CreateEventTestFixtures.sport)

        override suspend fun createEvent(event: EventCreationBo): EventBo {
            writes.add(event)
            release?.await()
            failure?.let { throw it }
            return CreateEventTestFixtures.published(event)
        }

        override suspend fun search(query: String, page: Int): LocationSearchBo {
            queries.add(query)
            if (query == "Old query") {
                try {
                    awaitCancellation()
                } finally {
                    oldSearchCancelled = true
                }
            }
            return LocationSearchBo(listOf(CreateEventTestFixtures.location), false, page)
        }
    }
}
