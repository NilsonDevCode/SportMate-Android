package com.sportmate.android.ui.create.form

import com.sportmate.android.domain.model.EventCreationBo

internal fun CreateEventForm.toBo(): EventCreationBo = EventCreationBo(
    sportId = requireNotNull(sport).id,
    municipalityId = requireNotNull(location).municipalityId,
    localityId = requireNotNull(requireNotNull(location).localityId),
    title = title.trim(),
    description = description.trim(),
    mapsUrl = mapsUrl.trim(),
    capacity = capacity.trim().toInt(),
    startsAt = requireNotNull(startsAt),
)
