package com.sportmate.android.ui.explore.state

import com.sportmate.android.domain.model.EventPageBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SportBo

internal data class ExploreEventState(
    val request: ExploreEventRequest,
    val sports: List<SportBo> = request.sports,
    val page: EventPageBo? = request.previous,
    val isLoading: Boolean = request.previous == null,
    val isLoadingMore: Boolean = request.previous != null,
    val error: NetworkFailure.Kind? = null,
    val loadMoreError: NetworkFailure.Kind? = null,
)
