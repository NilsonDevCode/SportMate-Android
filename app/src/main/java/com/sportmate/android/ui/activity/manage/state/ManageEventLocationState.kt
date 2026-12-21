package com.sportmate.android.ui.activity.manage.state

import com.sportmate.android.domain.model.LocationSearchBo
import com.sportmate.android.domain.model.NetworkFailure

internal class ManageEventLocationRequest(
    val query: String,
    val previous: LocationSearchBo? = null,
)

internal data class ManageEventLocationState(
    val request: ManageEventLocationRequest? = null,
    val results: LocationSearchBo? = request?.previous,
    val isLoading: Boolean = request != null,
    val error: NetworkFailure.Kind? = null,
) {
    fun resolve(current: ManageEventLocationRequest?): ManageEventLocationState =
        if (request === current) this else ManageEventLocationState(current)
}
