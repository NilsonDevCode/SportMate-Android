package com.sportmate.android.ui.create.form

import com.sportmate.android.R
import java.net.URI
import java.net.URISyntaxException
import kotlin.time.Instant

private const val MIN_ID = 1L
private const val MIN_CAPACITY = 1
private const val MAX_TITLE_LENGTH = 120
private const val MAX_DESCRIPTION_LENGTH = 2000
private const val MAX_MAPS_URL_LENGTH = 2048
private const val HTTPS = "https"
private val MAP_HOSTS = setOf("www.google.com", "maps.google.com", "google.com", "maps.app.goo.gl", "goo.gl")

internal fun CreateEventForm.validationError(now: Instant): Int? =
    validationError(now, sport?.id, location?.municipalityId, location?.localityId)

internal fun CreateEventForm.validationError(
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
    !isMapsUrlValid(mapsUrl.trim()) -> R.string.create_invalid_maps
    capacity.trim().toIntOrNull()?.let { it >= MIN_CAPACITY } != true -> R.string.create_invalid_capacity
    startsAt == null || startsAt <= now -> R.string.create_invalid_start
    else -> null
}

private fun isMapsUrlValid(value: String): Boolean {
    if (value.isBlank() || value.length > MAX_MAPS_URL_LENGTH) return false
    return try {
        val uri = URI(value)
        uri.scheme == HTTPS && uri.host in MAP_HOSTS && uri.userInfo == null
    } catch (_: URISyntaxException) {
        false
    }
}
