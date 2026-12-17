package com.sportmate.android.domain.model

data class LocationSearchBo(
    val results: List<LocationBo>,
    val hasMore: Boolean,
    val page: Int,
)
