package com.sportmate.android.ui.eventdetail.participant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.CreationExtras
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.ParticipantDetailsBo
import com.sportmate.android.domain.model.ParticipantDetailsPageBo
import com.sportmate.android.domain.model.RegistrationStatus
import com.sportmate.android.domain.repository.ParticipantRepository
import com.sportmate.android.domain.usecase.ExpelParticipantUseCase
import com.sportmate.android.domain.usecase.GetActiveParticipantsUseCase
import com.sportmate.android.domain.usecase.SessionUseCase
import com.sportmate.android.ui.activity.FakeActivitySession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val EVENT_ID = "event"
private const val REGISTRATION_ID = "registration"

@OptIn(ExperimentalCoroutinesApi::class)
class ParticipantViewModelTest {
    @Test
    fun successfulExpulsionRequestsExactlyOneAcknowledgedDetailRefresh() = runTest {
        withModel { model, repository ->
            model.open(EVENT_ID)
            runCurrent()
            model.requestExpulsion(REGISTRATION_ID)
            model.confirmExpulsion()
            runCurrent()
            assertEquals(1, repository.writes)
            assertEquals(2, repository.reads)
            assertTrue(model.uiState.value.items.isEmpty())
            assertTrue(model.uiState.value.needsEventRefresh)
            assertFalse(model.uiState.value.isExpelling)
            model.acknowledgeEventRefresh(EVENT_ID)
            model.open(EVENT_ID)
            runCurrent()
            assertFalse(model.uiState.value.needsEventRefresh)
            assertEquals(2, repository.reads)
        }
    }

    @Test
    fun rejectedExpulsionDoesNotRequestDetailRefresh() = runTest {
        withModel { model, repository ->
            repository.failure = NetworkFailure.Kind.FORBIDDEN
            model.open(EVENT_ID)
            runCurrent()
            model.requestExpulsion(REGISTRATION_ID)
            model.confirmExpulsion()
            runCurrent()
            assertEquals(1, repository.writes)
            assertEquals(1, model.uiState.value.items.size)
            assertEquals(NetworkFailure.Kind.FORBIDDEN, model.uiState.value.mutationError)
            assertFalse(model.uiState.value.needsEventRefresh)
            assertFalse(model.uiState.value.isExpelling)
        }
    }

    @Test
    fun uncertainMutationReconcilesWithoutReplayingDelete() = runTest {
        withModel { model, repository ->
            repository.failure = NetworkFailure.Kind.TIMEOUT
            model.open(EVENT_ID)
            runCurrent()
            model.requestExpulsion(REGISTRATION_ID)
            model.confirmExpulsion()
            runCurrent()
            assertEquals(1, repository.writes)
            assertTrue(model.uiState.value.needsEventRefresh)
            assertFalse(model.uiState.value.isExpelling)
        }
    }

    private suspend fun TestScope.withModel(block: suspend TestScope.(ParticipantViewModel, FakeParticipants) -> Unit) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        val repository = FakeParticipants()
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
                ParticipantViewModel(GetActiveParticipantsUseCase(repository), ExpelParticipantUseCase(repository),
                    SessionUseCase(FakeActivitySession())) as T
        }
        val model = ViewModelProvider.create(store, factory)[ParticipantViewModel::class]
        try { block(model, repository) }
        finally { store.clear(); runCurrent(); Dispatchers.resetMain() }
    }

    private class FakeParticipants : ParticipantRepository {
        var reads = 0
        var writes = 0
        var failure: NetworkFailure.Kind? = null
        private var items = listOf(ParticipantDetailsBo(REGISTRATION_ID, "Alex", "Example", RegistrationStatus.CONFIRMED, true))

        override suspend fun getActiveParticipants(eventId: String, page: Int, size: Int): ParticipantDetailsPageBo {
            reads++
            return ParticipantDetailsPageBo(items, page, if (items.isEmpty()) 0 else 1, items.size.toLong())
        }

        override suspend fun expelParticipant(eventId: String, registrationId: String) {
            writes++
            failure?.let { throw NetworkFailure(it) }
            items = emptyList()
        }
    }
}
