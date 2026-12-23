package com.sportmate.android.domain.model

import kotlin.time.Instant

data class EventBo(
    val id: String,
    val organizerType: EventOrganizerType,
    val organizerName: String,
    val sportId: Long,
    val municipalityId: Long,
    val localityId: Long,
    val location: EventLocationBo,
    val title: String,
    val description: String,
    val mapsUrl: String,
    val capacity: Int,
    val occupiedPlaces: Long,
    val availablePlaces: Long,
    val startsAt: Instant,
    val endsAt: Instant,
    val status: EventStatus,
    val revision: Long,
    val organizerUserId: String? = null,
    val townHallId: String? = null,
    val cancellationReason: String? = null,
)
