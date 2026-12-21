package com.sportmate.android.data.mapper

import com.sportmate.android.data.dto.EventLocationDto
import com.sportmate.android.domain.model.EventLocationBo

internal fun EventLocationDto.toBo(): EventLocationBo = EventLocationBo(
    municipalityName = municipalityName,
    localityName = localityName,
    zoneId = zoneId,
)
