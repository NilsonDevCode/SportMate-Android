package com.sportmate.android.data.mapper

import com.sportmate.android.data.dto.EventDto
import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventOrganizerType
import com.sportmate.android.domain.model.EventStatus
import kotlin.time.Instant

internal fun EventDto.toBo(): EventBo = EventBo(
    id = id,
    organizerType = EventOrganizerType.valueOf(organizerType.name),
    organizerName = organizerName,
    sportId = sportId,
    municipalityId = municipalityId,
    localityId = localityId,
    location = location.toBo(),
    title = title,
    description = description,
    mapsUrl = mapsUrl,
    capacity = capacity,
    occupiedPlaces = occupiedPlaces,
    availablePlaces = availablePlaces,
    startsAt = Instant.parse(startsAt),
    endsAt = Instant.parse(endsAt),
    status = EventStatus.valueOf(status.name),
    revision = revision,
    organizerUserId = organizerUserId,
    townHallId = townHallId,
    cancellationReason = cancellationReason,
)
