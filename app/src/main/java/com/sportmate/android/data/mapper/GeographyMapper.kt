package com.sportmate.android.data.mapper

import com.sportmate.android.data.dto.GeographySearchResponseDto
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.domain.model.LocationSearchBo
import com.sportmate.android.domain.model.spanishEventZone

internal fun GeographySearchResponseDto.toBo(): LocationSearchBo = LocationSearchBo(
    results = results.map { result ->
        LocationBo(
            municipalityId = result.municipalityId,
            municipalityName = result.municipalityName,
            localityId = result.localityId,
            localityName = result.localityName,
            provinceName = result.provinceName,
            postalCodes = result.postalCodes,
            zoneId = spanishEventZone(result.autonomousCommunityName),
        )
    },
    hasMore = hasMore,
    page = page,
)
