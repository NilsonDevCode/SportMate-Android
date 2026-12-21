package com.sportmate.android.ui.explore.state

import com.sportmate.android.ui.explore.filter.ExploreFilters

internal data class ExploreFormState(
    val filters: ExploreFilters = ExploreFilters(),
    val validationError: Int? = null,
)
