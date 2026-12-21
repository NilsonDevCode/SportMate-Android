package com.sportmate.android.ui.explore.state

import com.sportmate.android.domain.model.LocationSearchBo

internal class ExploreLocationRequest(
    val query: String,
    val previous: LocationSearchBo?,
    val loadMore: Boolean,
)
