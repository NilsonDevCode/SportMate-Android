package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class EventPageDto(
    val events: List<EventDto>,
    val page: Int,
    val totalPages: Int,
    val totalElements: Long,
)
