package com.sportmate.android.ui.home.state

import com.sportmate.android.ui.home.HomeUiState

internal data class HomeResult(
    val request: HomeRequest? = null,
    val state: HomeUiState = HomeUiState(),
)
