package com.sportmate.android.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.CreationExtras
import com.sportmate.android.domain.model.EventFilterBo
import com.sportmate.android.domain.model.EventPageBo
import com.sportmate.android.domain.model.EventStatus
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.domain.model.LocationSearchBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SportBo
import com.sportmate.android.domain.repository.EventRepository
import com.sportmate.android.domain.repository.GeographyRepository
import com.sportmate.android.domain.repository.SportRepository
import com.sportmate.android.domain.usecase.GetEventsUseCase
import com.sportmate.android.domain.usecase.GetSportsUseCase
import com.sportmate.android.domain.usecase.SearchLocationsUseCase
import com.sportmate.android.ui.explore.filter.ExploreFilters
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExploreViewModelTest {
    @Test
    fun filtersAreAppliedOnlyOnRequestAndCancelObsoleteQuery() = runTest {
        withModel { model, events, _ ->
            runCurrent()
            assertEquals(EventFilterBo(status = EventStatus.PUBLISHED), events.calls.single().first)
            model.onFiltersChanged(ExploreFilters(text = FIRST_QUERY))
            runCurrent()
            assertEquals(1, events.calls.size)
            model.onApply()
            runCurrent()
            assertEquals(FIRST_QUERY, events.calls.last().first.text)
            model.onFiltersChanged(ExploreFilters(text = SECOND_QUERY))
            model.onApply()
            runCurrent()
            assertTrue(events.cancelled)
            assertEquals(SECOND_QUERY, events.calls.last().first.text)
            assertFalse(model.uiState.value.isLoading)
            model.onLoadMore()
            runCurrent()
            assertEquals(SECOND_QUERY, events.calls.last().first.text)
            assertEquals(1, events.calls.last().second)
            assertEquals(1, model.uiState.value.page?.page)
        }
    }

    @Test
    fun editingLocationCancelsObsoleteSearch() = runTest {
        withModel { model, _, geography ->
            model.onFiltersChanged(ExploreFilters(locationQuery = FIRST_QUERY))
            model.onSearchLocations()
            runCurrent()
            model.onFiltersChanged(ExploreFilters(locationQuery = SECOND_QUERY))
            model.onSearchLocations()
            runCurrent()
            assertTrue(geography.cancelled)
            assertEquals(listOf(LOCATION), model.uiState.value.locations?.results)
            assertFalse(model.uiState.value.isSearchingLocations)
            model.onLocationSelected(LOCATION)
            runCurrent()
            assertEquals(LOCATION, model.uiState.value.filters.location)
            assertNull(model.uiState.value.locations)
        }
    }

    @Test
    fun failedPaginationRetainsPreviousPageAndCanRetry() = runTest {
        withModel { model, events, _ ->
            runCurrent()
            val previous = model.uiState.value.page
            events.failNextPage = true
            model.onLoadMore()
            runCurrent()
            assertEquals(previous, model.uiState.value.page)
            assertEquals(NetworkFailure.Kind.SERVER, model.uiState.value.loadMoreError)
            assertFalse(model.uiState.value.isLoadingMore)
            events.failNextPage = false
            model.onLoadMore()
            runCurrent()
            assertEquals(1, model.uiState.value.page?.page)
            assertNull(model.uiState.value.loadMoreError)
        }
    }

    @Test
    fun statusSwitchPreservesAppliedFiltersAndRestartsPagination() = runTest {
        withModel { model, events, _ ->
            runCurrent()
            model.onFiltersChanged(ExploreFilters(text = SECOND_QUERY))
            model.onApply()
            runCurrent()
            model.onLoadMore()
            runCurrent()
            model.onStatusChanged(EventStatus.IN_PROGRESS)
            runCurrent()
            assertEquals(EventStatus.IN_PROGRESS, model.uiState.value.status)
            assertEquals(EventFilterBo(text = SECOND_QUERY, status = EventStatus.IN_PROGRESS) to 0, events.calls.last())
            model.onLoadMore()
            runCurrent()
            assertEquals(EventStatus.IN_PROGRESS, events.calls.last().first.status)
            assertEquals(1, events.calls.last().second)
            model.onRetry()
            runCurrent()
            assertEquals(EventStatus.IN_PROGRESS, events.calls.last().first.status)
            assertEquals(0, events.calls.last().second)
            model.onClear()
            runCurrent()
            assertEquals(EventFilterBo(status = EventStatus.IN_PROGRESS) to 0, events.calls.last())
        }
    }

    private suspend fun TestScope.withModel(
        block: suspend TestScope.(ExploreViewModel, FakeEvents, FakeGeography) -> Unit,
    ) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        val events = FakeEvents()
        val geography = FakeGeography()
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
                ExploreViewModel(GetEventsUseCase(events), GetSportsUseCase(FakeSports()),
                    SearchLocationsUseCase(geography)) as T
        }
        val model = ViewModelProvider.create(store, factory)[ExploreViewModel::class]
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.uiState.collect() }
        try {
            block(model, events, geography)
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
        var cancelled = false
        var failNextPage = false
        override suspend fun getEvents(filters: EventFilterBo, page: Int, size: Int): EventPageBo {
            calls.add(filters to page)
            if (filters.text == FIRST_QUERY) {
                try { awaitCancellation() } finally { cancelled = true }
            }
            if (page > 0 && failNextPage) throw NetworkFailure(NetworkFailure.Kind.SERVER)
            return EventPageBo(emptyList(), page, 2, (size + 1).toLong())
        }
    }

    private class FakeGeography : GeographyRepository {
        var cancelled = false
        override suspend fun search(query: String, page: Int): LocationSearchBo {
            if (query == FIRST_QUERY) {
                try { awaitCancellation() } finally { cancelled = true }
            }
            return LocationSearchBo(listOf(LOCATION), false, page)
        }
    }

    private class FakeSports : SportRepository {
        override suspend fun getSports(): List<SportBo> = emptyList()
    }

    companion object {
        private const val FIRST_QUERY = "First query"
        private const val SECOND_QUERY = "Second query"
        private val LOCATION = LocationBo(2L, "Elche", 3L, "Elche", "Alicante", listOf("03201"))
    }
}
