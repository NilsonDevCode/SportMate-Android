package com.sportmate.android.ui.home

import com.sportmate.android.domain.model.EventPageBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SportBo

data class HomeUiState(
    val page: EventPageBo? = null,
    val sports: Map<Long, SportBo> = emptyMap(),
    val error: NetworkFailure.Kind? = null,
    val isLoadingMore: Boolean = false,
    val loadMoreError: NetworkFailure.Kind? = null,
    val isRetryBlocked: Boolean = false,
) {
    val isLoading: Boolean
        get() = page == null && error == null
}
