package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class GeographySearchResponseDto(
    val results: List<GeographySearchResultDto>,
    val page: Int,
    val size: Int,
    val hasMore: Boolean,
)
