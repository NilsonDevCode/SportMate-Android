package com.sportmate.android.ui.register

import androidx.annotation.StringRes
import com.sportmate.android.domain.model.LocationSearchBo

sealed interface LocationSearchState {
    data object Idle : LocationSearchState
    data object Loading : LocationSearchState
    data class Results(
        val value: LocationSearchBo,
        val isLoadingMore: Boolean = false,
        @StringRes val loadMoreErrorRes: Int? = null,
    ) : LocationSearchState
    data class Error(@StringRes val messageRes: Int) : LocationSearchState
}
