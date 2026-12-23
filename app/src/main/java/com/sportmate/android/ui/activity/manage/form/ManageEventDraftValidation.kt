package com.sportmate.android.ui.activity.manage.form

import com.sportmate.android.R
import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.ui.eventform.validationError
import kotlin.time.Instant

private const val MAX_REASON_LENGTH = 500
private const val ORGANIZER_PLACE = 1L

internal fun ManageEventDraft.validationError(original: EventBo, now: Instant): Int? {
    val location = fields.location
    val keepLocation = location == null && fields.locationQuery.isBlank()
    val common = fields.validationError(
        now = now,
        sportId = fields.sport?.id ?: original.sportId,
        municipalityId = if (keepLocation) original.municipalityId else location?.municipalityId,
        localityId = if (keepLocation) original.localityId else location?.localityId,
    )
    if (common != null) return common
    val update = toUpdate(original).event
    return when {
        update.capacity.toLong() < original.occupiedPlaces -> R.string.manage_capacity_occupied
        changeReason.length > MAX_REASON_LENGTH -> R.string.manage_invalid_change_reason
        original.occupiedPlaces > ORGANIZER_PLACE &&
            (update.startsAt != original.startsAt || update.endsAt != original.endsAt || update.mapsUrl != original.mapsUrl ||
                update.municipalityId != original.municipalityId || update.localityId != original.localityId) &&
            changeReason.isBlank() -> R.string.manage_reason_required
        else -> null
    }
}

internal fun ManageEventDraft.cancellationError(): Int? =
    if (cancellationReason.isBlank() || cancellationReason.trim().length > MAX_REASON_LENGTH) {
        R.string.manage_invalid_cancellation_reason
    } else null
