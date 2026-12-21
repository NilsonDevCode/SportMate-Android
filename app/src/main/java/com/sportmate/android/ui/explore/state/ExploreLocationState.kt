package com.sportmate.android.ui.explore.state

import com.sportmate.android.domain.model.LocationSearchBo
import com.sportmate.android.domain.model.NetworkFailure

internal data class ExploreLocationState(
    val request: ExploreLocationRequest? = null,
    val results: LocationSearchBo? = request?.previous,
    val isSearching: Boolean = request != null,
    val error: NetworkFailure.Kind? = null,
)
