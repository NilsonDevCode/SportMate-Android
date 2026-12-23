package com.sportmate.android.ui.eventform

import com.sportmate.android.R
import com.sportmate.android.domain.model.MapsUrlPolicy
import kotlin.time.Instant

private const val MIN_ID = 1L
private const val MIN_CAPACITY = 1
private const val MAX_TITLE_LENGTH = 120
private const val MAX_DESCRIPTION_LENGTH = 2000

internal fun EventForm.validationError(now: Instant): Int? =
    validationError(now, sport?.id, location?.municipalityId, location?.localityId)

internal fun EventForm.validationError(
    now: Instant,
    sportId: Long?,
    municipalityId: Long?,
    localityId: Long?,
): Int? = when {
    title.isBlank() || title.trim().length > MAX_TITLE_LENGTH -> R.string.create_invalid_title
    description.isBlank() || description.trim().length > MAX_DESCRIPTION_LENGTH -> R.string.create_invalid_description
    sportId == null || sportId < MIN_ID -> R.string.create_invalid_sport
    municipalityId == null || municipalityId < MIN_ID ||
        localityId == null || localityId < MIN_ID -> R.string.create_invalid_location
    !MapsUrlPolicy.isValid(mapsUrl.trim()) -> R.string.create_invalid_maps
    capacity.trim().toIntOrNull()?.let { it >= MIN_CAPACITY } != true -> R.string.create_invalid_capacity
    startsAt == null || startsAt <= now -> R.string.create_invalid_start
    endsAt == null || endsAt <= startsAt -> R.string.create_invalid_end
    else -> null
}
