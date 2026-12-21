package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class EventCancellationRequestDto(val reason: String)
