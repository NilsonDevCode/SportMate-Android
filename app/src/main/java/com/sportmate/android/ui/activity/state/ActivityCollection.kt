package com.sportmate.android.ui.activity.state

import com.sportmate.android.domain.model.NetworkFailure

data class ActivityCollection<T>(
    val items: List<T> = emptyList(),
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val error: NetworkFailure.Kind? = null,
)
