package com.sportmate.android.ui.activity.manage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.CreationExtras
import com.sportmate.android.R
import com.sportmate.android.domain.model.EventStatus
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.usecase.CancelEventUseCase
import com.sportmate.android.domain.usecase.GetEventUseCase
import com.sportmate.android.domain.usecase.GetSportsUseCase
import com.sportmate.android.domain.usecase.SearchLocationsUseCase
import com.sportmate.android.domain.usecase.SessionUseCase
import com.sportmate.android.domain.usecase.UpdateEventUseCase
import com.sportmate.android.ui.activity.ActivityTestFixtures
import com.sportmate.android.ui.activity.FakeActivityBackend
import com.sportmate.android.ui.activity.FakeActivitySession
import kotlinx.coroutines.CompletableDeferred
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
class ManageEventViewModelTest {
    private val original = ActivityTestFixtures.event()

    @Test
    fun duplicateSaveDoesNotReplayAndServerResponseIsAuthoritative() = runTest {
        withModel { model, backend ->
            model.onOpen(original.id)
            runCurrent()
            val response = original.copy(title = "Updated title", revision = 5L, occupiedPlaces = 4L, availablePlaces = 6L)
            backend.writeResponse = response
            backend.writeRelease = CompletableDeferred()
            model.onFieldsChanged(model.uiState.value.draft.fields.copy(title = response.title))
            model.onSave()
            model.onSave()
            runCurrent()
            assertEquals(1, backend.updates.size)
            assertEquals(original.revision, backend.updates.single().revision)
            assertEquals(response.title, backend.updates.single().update.event.title)
            assertTrue(model.uiState.value.submission.isSubmitting)
            backend.writeRelease?.complete(Unit)
            runCurrent()
            assertEquals(response, model.uiState.value.submission.updatedEvent)
            model.onSave()
            runCurrent()
            assertEquals(1, backend.updates.size)
        }
    }

    @Test
    fun conflictRequiresExplicitReloadAndUsesNewRevision() = runTest {
        withModel { model, backend ->
            model.onOpen(original.id)
            runCurrent()
            backend.writeFailure = NetworkFailure(NetworkFailure.Kind.CONFLICT, status = 409)
            model.onSave()
            runCurrent()
            assertTrue(model.uiState.value.submission.needsReload)
            model.onSave()
            runCurrent()
            assertEquals(1, backend.updates.size)
            val newer = original.copy(revision = 8L, title = "New server title")
            backend.details[original.id] = newer
            backend.writeFailure = null
            backend.writeResponse = newer.copy(revision = 9L)
            model.onReload()
            runCurrent()
            assertEquals(newer.title, model.uiState.value.draft.fields.title)
            assertEquals(1, backend.updates.size)
            model.onSave()
            runCurrent()
            assertEquals(listOf(4L, 8L), backend.updates.map { it.revision })
        }
    }

    @Test
    fun cancellationNeedsReasonAndExplicitConfirmation() = runTest {
        withModel { model, backend ->
            model.onOpen(original.id)
            runCurrent()
            model.onRequestCancellation()
            runCurrent()
            assertEquals(R.string.manage_invalid_cancellation_reason, model.uiState.value.submission.validationError)
            model.onCancellationReason("  Weather warning  ")
            model.onConfirmCancellation()
            runCurrent()
            assertTrue(backend.cancellations.isEmpty())
            model.onRequestCancellation()
            runCurrent()
            assertTrue(model.uiState.value.submission.confirmCancellation)
            model.onDismissCancellation()
            model.onConfirmCancellation()
            runCurrent()
            assertTrue(backend.cancellations.isEmpty())
            model.onRequestCancellation()
            val response = original.copy(status = EventStatus.CANCELLED, cancellationReason = "Weather warning", revision = 5L)
            backend.writeResponse = response
            model.onConfirmCancellation()
            model.onConfirmCancellation()
            runCurrent()
            assertEquals(listOf(FakeActivityBackend.CancelCall(original.id, "Weather warning")), backend.cancellations)
            assertEquals(response, model.uiState.value.submission.updatedEvent)
        }
    }

    @Test
    fun otherCitizensEventCannotBeManagedFromClient() = runTest {
        withModel { model, backend ->
            backend.details[original.id] = original.copy(organizerUserId = ActivityTestFixtures.OTHER_ID)
            model.onOpen(original.id)
            runCurrent()
            assertFalse(model.uiState.value.canEdit)
            model.onSave()
            model.onRequestCancellation()
            model.onConfirmCancellation()
            runCurrent()
            assertTrue(backend.updates.isEmpty())
            assertTrue(backend.cancellations.isEmpty())
        }
    }

    @Test
    fun uncertainWriteCannotBeRepeatedBeforeReadingServerState() = runTest {
        withModel { model, backend ->
            model.onOpen(original.id)
            runCurrent()
            backend.writeFailure = NetworkFailure(NetworkFailure.Kind.TIMEOUT)
            model.onSave()
            runCurrent()
            assertTrue(model.uiState.value.submission.needsReload)
            assertNull(model.uiState.value.submission.updatedEvent)
            model.onSave()
            runCurrent()
            assertEquals(1, backend.updates.size)
        }
    }

    @Test
    fun newLocationQueryCancelsObsoleteRead() = runTest {
        withModel { model, backend ->
            model.onOpen(original.id)
            runCurrent()
            backend.suspendLocationQuery = "Old query"
            model.onFieldsChanged(model.uiState.value.draft.fields.copy(locationQuery = "Old query"))
            model.onSearchLocations()
            runCurrent()
            model.onFieldsChanged(model.uiState.value.draft.fields.copy(locationQuery = "Torrellano"))
            model.onSearchLocations()
            runCurrent()
            assertTrue(backend.locationCancelled)
            assertEquals(listOf("Old query", "Torrellano"), backend.locationQueries)
            assertEquals(listOf(ActivityTestFixtures.location), model.uiState.value.locations?.results)
        }
    }

    private suspend fun TestScope.withModel(block: suspend TestScope.(ManageEventViewModel, FakeActivityBackend) -> Unit) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        val backend = FakeActivityBackend()
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
                ManageEventViewModel(GetEventUseCase(backend), GetSportsUseCase(backend), SearchLocationsUseCase(backend),
                    UpdateEventUseCase(backend), CancelEventUseCase(backend), SessionUseCase(FakeActivitySession())) as T
        }
        val model = ViewModelProvider.create(store, factory)[ManageEventViewModel::class]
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
