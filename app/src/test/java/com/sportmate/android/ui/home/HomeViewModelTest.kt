package com.sportmate.android.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.CreationExtras
import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.EventFilterBo
import com.sportmate.android.domain.model.EventPageBo
import com.sportmate.android.domain.model.EventStatus
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SportBo
import com.sportmate.android.domain.repository.EventRepository
import com.sportmate.android.domain.repository.SportRepository
import com.sportmate.android.domain.usecase.GetEventsUseCase
import com.sportmate.android.domain.usecase.GetSportsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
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
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @Test
    fun residenceIsAppliedAndPaginationKeepsFilter() = runTest {
        withModel { model, repository ->
            model.onCitizenChanged(citizen(2L))
            runCurrent()
            assertEquals(EventFilterBo(municipalityId = 2L, localityId = 3L, status = EventStatus.PUBLISHED), repository.calls.single().first)
            model.onLoadMore()
            runCurrent()
            assertEquals(listOf(0, 1), repository.calls.map { it.second })
            assertEquals(repository.calls.first().first, repository.calls.last().first)
            assertFalse(model.uiState.value.isLoading)
            assertEquals(1, model.uiState.value.page?.page)
        }
    }

    @Test
    fun changedResidenceCancelsPreviousRequest() = runTest {
        withModel { model, repository ->
            repository.suspendMunicipality = 2L
            model.onCitizenChanged(citizen(2L))
            runCurrent()
            model.onCitizenChanged(citizen(4L))
            runCurrent()
            assertTrue(repository.cancelled)
            assertEquals(4L, repository.calls.last().first.municipalityId)
            assertFalse(model.uiState.value.isLoading)
        }
    }

    @Test
    fun errorAllowsExplicitRefresh() = runTest {
        withModel { model, repository ->
            repository.fail = true
            model.onCitizenChanged(citizen(2L))
            runCurrent()
            assertEquals(NetworkFailure.Kind.SERVER, model.uiState.value.error)
            repository.fail = false
            model.onRefresh()
            runCurrent()
            assertEquals(2, repository.calls.size)
            assertEquals(null, model.uiState.value.error)
        }
    }

    private suspend fun TestScope.withModel(block: suspend TestScope.(HomeViewModel, FakeEvents) -> Unit) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        val repository = FakeEvents()
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
                HomeViewModel(GetEventsUseCase(repository), GetSportsUseCase(FakeSports())) as T
        }
        val model = ViewModelProvider.create(store, factory)[HomeViewModel::class]
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.uiState.collect() }
        try {
            block(model, repository)
        } finally {
            collector.cancel()
            store.clear()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    private class FakeEvents : EventRepository {
        override suspend fun getEvent(eventId: String): com.sportmate.android.domain.model.EventBo = error("Detail is not used by discovery tests.")

        val calls = mutableListOf<Pair<EventFilterBo, Int>>()
        var suspendMunicipality: Long? = null
        var cancelled = false
        var fail = false
        override suspend fun getEvents(filters: EventFilterBo, page: Int, size: Int): EventPageBo {
            calls.add(filters to page)
            if (filters.municipalityId == suspendMunicipality && suspendMunicipality != null) {
                try { awaitCancellation() } finally { cancelled = true }
            }
            if (fail) throw NetworkFailure(NetworkFailure.Kind.SERVER)
            return EventPageBo(emptyList(), page, 2, (size + 1).toLong())
        }
    }

    private class FakeSports : SportRepository {
        override suspend fun getSports(): List<SportBo> = emptyList()
    }

    private fun citizen(municipality: Long) = CitizenBo("citizen", "Alex", "Example", "alex@example.test", municipality, 3L, null)
}
