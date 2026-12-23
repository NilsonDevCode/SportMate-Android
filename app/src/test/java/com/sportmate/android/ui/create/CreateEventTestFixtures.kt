package com.sportmate.android.ui.create

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventCreationBo
import com.sportmate.android.domain.model.EventLocationBo
import com.sportmate.android.domain.model.EventOrganizerType
import com.sportmate.android.domain.model.EventStatus
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.domain.model.SportBo
import com.sportmate.android.domain.model.SportCategory
import com.sportmate.android.ui.eventform.EventForm
import kotlin.time.Instant

internal object CreateEventTestFixtures {
    val now = Instant.parse("2026-12-21T12:00:00Z")
    val start = Instant.parse("2099-01-15T17:00:00Z")
    val sport = SportBo(1L, "FOOTBALL", "Football", SportCategory.TEAM_SPORTS, "Team sports")
    val location = LocationBo(2L, "Elche", 3L, "Elche", "Alicante", listOf("03201"))
    val form = EventForm(
        title = "Football match",
        description = "Open sporting event",
        mapsUrl = "https://www.google.com/maps/search/?api=1&query=Elche",
        capacity = "10",
        sport = sport,
        location = location,
        locationQuery = "Elche",
        startsAt = start,
        endsAt = Instant.parse("2099-01-15T18:00:00Z"),
    )

    fun published(event: EventCreationBo): EventBo = EventBo(
        id = "00000000-0000-0000-0000-000000000001",
        organizerType = EventOrganizerType.PRIVATE,
        organizerName = "Example citizen",
        sportId = event.sportId,
        municipalityId = event.municipalityId,
        localityId = event.localityId,
        location = EventLocationBo("Elche", "Elche", "Europe/Madrid"),
        title = event.title,
        description = event.description,
        mapsUrl = event.mapsUrl,
        capacity = event.capacity,
        occupiedPlaces = 1L,
        availablePlaces = event.capacity.toLong() - 1L,
        startsAt = event.startsAt,
        endsAt = event.endsAt,
        status = EventStatus.PUBLISHED,
        revision = 0L,
        organizerUserId = "00000000-0000-0000-0000-000000000002",
    )
}
