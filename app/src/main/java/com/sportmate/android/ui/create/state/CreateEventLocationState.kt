package com.sportmate.android.ui.create.state

import com.sportmate.android.domain.model.LocationSearchBo
import com.sportmate.android.domain.model.NetworkFailure

internal class CreateEventLocationRequest(
    val query: String,
    val previous: LocationSearchBo? = null,
)

internal data class CreateEventLocationState(
    val request: CreateEventLocationRequest? = null,
    val results: LocationSearchBo? = request?.previous,
    val isLoading: Boolean = request != null,
    val error: NetworkFailure.Kind? = null,
)
