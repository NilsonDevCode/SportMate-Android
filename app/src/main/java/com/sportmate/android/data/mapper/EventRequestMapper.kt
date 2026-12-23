package com.sportmate.android.data.mapper

import com.sportmate.android.data.dto.EventRequestDto
import com.sportmate.android.domain.model.EventCreationBo

internal fun EventCreationBo.toDto(): EventRequestDto = EventRequestDto(
    sportId = sportId,
    municipalityId = municipalityId,
    localityId = localityId,
    title = title,
    description = description,
    mapsUrl = mapsUrl,
    capacity = capacity,
    startsAt = startsAt.toString(),
    endsAt = endsAt.toString(),
)
