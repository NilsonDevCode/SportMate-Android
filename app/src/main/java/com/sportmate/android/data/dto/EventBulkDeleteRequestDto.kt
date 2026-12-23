package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class EventBulkDeleteRequestDto(val eventIds: List<String>)
