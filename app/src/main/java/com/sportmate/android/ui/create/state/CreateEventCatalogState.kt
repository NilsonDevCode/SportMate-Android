package com.sportmate.android.ui.create.state

import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SportBo

internal class CreateEventCatalogRequest

internal data class CreateEventCatalogState(
    val request: CreateEventCatalogRequest,
    val sports: List<SportBo> = emptyList(),
    val isLoading: Boolean = true,
    val error: NetworkFailure.Kind? = null,
)
