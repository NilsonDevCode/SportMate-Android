package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class EventLocationDto(
    val municipalityName: String,
    val localityName: String,
    val zoneId: String,
)
