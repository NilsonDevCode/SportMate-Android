package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class EventDto(
    val id: String,
    val organizerType: EventOrganizerTypeEnum,
    val organizerName: String,
    val sportId: Long,
    val municipalityId: Long,
    val localityId: Long,
    val location: EventLocationDto,
    val title: String,
    val description: String,
    val mapsUrl: String,
    val capacity: Int,
    val occupiedPlaces: Long,
    val availablePlaces: Long,
    val startsAt: String,
    val endsAt: String,
    val status: EventStatusEnum,
    val revision: Long,
    val organizerUserId: String? = null,
    val townHallId: String? = null,
    val cancellationReason: String? = null,
)
