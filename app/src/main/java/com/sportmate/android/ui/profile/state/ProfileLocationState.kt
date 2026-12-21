package com.sportmate.android.ui.profile.state

import com.sportmate.android.domain.model.LocationSearchBo
import com.sportmate.android.domain.model.NetworkFailure

internal class ProfileLocationRequest(
    val query: String,
    val previous: LocationSearchBo? = null,
)

internal data class ProfileLocationState(
    val request: ProfileLocationRequest? = null,
    val results: LocationSearchBo? = request?.previous,
    val isLoading: Boolean = request != null,
    val error: NetworkFailure.Kind? = null,
)

internal fun resolveLocationState(request: ProfileLocationRequest?, state: ProfileLocationState): ProfileLocationState =
    if (state.request === request) state else ProfileLocationState(request)
