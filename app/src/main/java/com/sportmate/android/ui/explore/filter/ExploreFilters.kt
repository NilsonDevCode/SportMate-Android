package com.sportmate.android.ui.explore.filter

import com.sportmate.android.R
import com.sportmate.android.domain.model.AuthValidation
import com.sportmate.android.domain.model.EventFilterBo
import com.sportmate.android.domain.model.EventOrganizerType
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.domain.model.SportCategory
import kotlin.time.Instant

private const val EMPTY_TEXT = ""
private const val MAX_QUERY_LENGTH = 120
private const val DATE_SUFFIX = "T00:00:00Z"
private const val DATE_PATTERN = "[0-9]{4}-[0-9]{2}-[0-9]{2}"

data class ExploreFilters(
    val text: String = EMPTY_TEXT,
    val locationQuery: String = EMPTY_TEXT,
    val location: LocationBo? = null,
    val postalCode: String = EMPTY_TEXT,
    val sportId: Long? = null,
    val category: SportCategory? = null,
    val organizer: EventOrganizerType? = null,
    val from: String = EMPTY_TEXT,
    val to: String = EMPTY_TEXT,
    val availableOnly: Boolean = false,
) {
    fun validationError(): Int? {
        val start = parseDate(from)
        val end = parseDate(to)
        return when {
            text.trim().length > MAX_QUERY_LENGTH -> R.string.explore_invalid_text
            locationQuery.isNotBlank() && location == null -> R.string.explore_select_location
            postalCode.isNotBlank() && !AuthValidation.isPostalCodeValid(postalCode.trim()) ->
                R.string.explore_invalid_postal
            from.isNotBlank() && start == null -> R.string.explore_invalid_date
            to.isNotBlank() && end == null -> R.string.explore_invalid_date
            start != null && end != null && start >= end -> R.string.explore_invalid_range
            else -> null
        }
    }

    fun toBo(): EventFilterBo = EventFilterBo(
        text = text.trim().ifEmpty { null },
        municipalityId = location?.municipalityId,
        localityId = location?.localityId,
        postalCode = postalCode.trim().ifEmpty { null },
        sportId = sportId,
        category = category,
        organizerType = organizer,
        from = parseDate(from),
        to = parseDate(to),
        availableOnly = true.takeIf { availableOnly },
    )

    private fun parseDate(value: String): Instant? {
        val date = value.trim()
        if (!Regex(DATE_PATTERN).matches(date)) return null
        return try {
            Instant.parse(date + DATE_SUFFIX)
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}
