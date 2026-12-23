package com.sportmate.android.ui.eventform

import com.sportmate.android.domain.model.EventCreationBo

internal fun EventForm.toBo(): EventCreationBo = EventCreationBo(
    sportId = requireNotNull(sport).id,
    municipalityId = requireNotNull(location).municipalityId,
    localityId = requireNotNull(requireNotNull(location).localityId),
    title = title.trim(),
    description = description.trim(),
    mapsUrl = mapsUrl.trim(),
    capacity = capacity.trim().toInt(),
    startsAt = requireNotNull(startsAt),
    endsAt = requireNotNull(endsAt),
)
