package com.sportmate.android.ui.activity

import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventLocationBo
import com.sportmate.android.domain.model.EventOrganizerType
import com.sportmate.android.domain.model.EventRegistrationBo
import com.sportmate.android.domain.model.EventStatus
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.domain.model.RegistrationStatus
import com.sportmate.android.domain.model.SportBo
import com.sportmate.android.domain.model.SportCategory
import java.util.UUID
import kotlin.time.Instant

internal object ActivityTestFixtures {
    const val CITIZEN_ID = "00000000-0000-0000-0000-000000000001"
    const val OTHER_ID = "00000000-0000-0000-0000-000000000002"
    val now = Instant.parse("2026-12-21T12:00:00Z")
    val future = Instant.parse("2099-01-15T17:00:00Z")
    val past = Instant.parse("2020-01-15T17:00:00Z")
    val citizen = CitizenBo(CITIZEN_ID, "Example", "Citizen", "example@example.com", 2L, 3L, "03201")
    val sport = SportBo(1L, "FOOTBALL", "Football", SportCategory.TEAM_SPORTS, "Team sports")
    val location = LocationBo(2L, "Elche", 4L, "Torrellano", "Alicante", listOf("03320"))

    fun event(number: Long = 1L, owner: String = CITIZEN_ID): EventBo = EventBo(
        id = UUID(1L, number).toString(), organizerType = EventOrganizerType.PRIVATE, organizerName = "Example organizer",
        sportId = sport.id, municipalityId = 2L, localityId = 3L,
        location = EventLocationBo("Elche", "Elche", "Europe/Madrid"), title = "Sport event $number", description = "Open event",
        mapsUrl = "https://www.google.com/maps/search/?api=1&query=Elche", capacity = 10,
        occupiedPlaces = 3L, availablePlaces = 7L, startsAt = future, endsAt = Instant.parse("2099-01-15T18:00:00Z"), status = EventStatus.PUBLISHED,
        revision = 4L, organizerUserId = owner,
    )

    fun registration(event: EventBo, number: Long = 1L, status: RegistrationStatus = RegistrationStatus.CONFIRMED): EventRegistrationBo =
        EventRegistrationBo(UUID(2L, number).toString(), event.id, status, now, now, CITIZEN_ID,
            reconfirmationRevision = if (status == RegistrationStatus.PENDING_RECONFIRMATION) event.revision else null)
}
