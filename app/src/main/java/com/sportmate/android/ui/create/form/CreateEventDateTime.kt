package com.sportmate.android.ui.create.form

import java.util.Calendar
import java.util.TimeZone
import kotlin.time.Instant

private const val UTC_ZONE = "UTC"

internal fun datePickerMillis(value: Instant, zone: TimeZone): Long {
    val local = Calendar.getInstance(zone).apply { timeInMillis = value.toEpochMilliseconds() }
    return Calendar.getInstance(TimeZone.getTimeZone(UTC_ZONE)).apply {
        clear()
        set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

internal fun eventStartInstant(dateMillis: Long, hour: Int, minute: Int, zone: TimeZone): Instant? {
    val date = Calendar.getInstance(TimeZone.getTimeZone(UTC_ZONE)).apply { timeInMillis = dateMillis }
    return try {
        val local = Calendar.getInstance(zone).apply {
            clear()
            isLenient = false
            set(date.get(Calendar.YEAR), date.get(Calendar.MONTH), date.get(Calendar.DAY_OF_MONTH), hour, minute)
        }
        Instant.fromEpochMilliseconds(local.timeInMillis)
    } catch (_: IllegalArgumentException) {
        null
    }
}
