package com.sportmate.android.ui.eventform

import java.util.Calendar
import java.util.TimeZone
import kotlin.time.Instant

private const val UTC_ZONE = "UTC"
private const val DAY_MILLIS = 86_400_000L

internal fun datePickerMillis(value: Instant, zone: TimeZone): Long {
    val local = Calendar.getInstance(zone).apply { timeInMillis = value.toEpochMilliseconds() }
    return Calendar.getInstance(TimeZone.getTimeZone(UTC_ZONE)).apply {
        clear()
        set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

internal fun eventStartInstant(dateMillis: Long, hour: Int, minute: Int, zone: TimeZone): Instant? {
    val date = Calendar.getInstance(TimeZone.getTimeZone(UTC_ZONE)).apply { timeInMillis = dateMillis }
    val wallTime = try {
        Calendar.getInstance(TimeZone.getTimeZone(UTC_ZONE)).apply {
            clear()
            isLenient = false
            set(date.get(Calendar.YEAR), date.get(Calendar.MONTH), date.get(Calendar.DAY_OF_MONTH), hour, minute)
        }.timeInMillis
    } catch (_: IllegalArgumentException) {
        return null
    }
    // The Spanish civil zones change offsets at most once in this interval.
    val offsets = setOf(zone.getOffset(wallTime - DAY_MILLIS), zone.getOffset(wallTime), zone.getOffset(wallTime + DAY_MILLIS))
    val candidates = offsets.map { wallTime - it }.filter { candidate ->
        candidate + zone.getOffset(candidate) == wallTime
    }.distinct()
    return candidates.singleOrNull()?.let { Instant.fromEpochMilliseconds(it) }
}
