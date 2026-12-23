package com.sportmate.android.ui.explore

import com.sportmate.android.domain.model.EventPageBo
import com.sportmate.android.domain.model.EventStatus
import com.sportmate.android.domain.model.LocationSearchBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SportBo
import com.sportmate.android.ui.explore.filter.ExploreFilters

data class ExploreUiState(
    val filters: ExploreFilters = ExploreFilters(),
    val sports: List<SportBo> = emptyList(),
    val page: EventPageBo? = null,
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val error: NetworkFailure.Kind? = null,
    val loadMoreError: NetworkFailure.Kind? = null,
    val validationError: Int? = null,
    val isRetryBlocked: Boolean = false,
    val locations: LocationSearchBo? = null,
    val isSearchingLocations: Boolean = false,
    val locationError: NetworkFailure.Kind? = null,
    val status: EventStatus = EventStatus.PUBLISHED,
)
