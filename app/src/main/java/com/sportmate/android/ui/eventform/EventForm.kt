package com.sportmate.android.ui.eventform

import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.domain.model.SportBo
import kotlin.time.Instant

private const val EMPTY_TEXT = ""

data class EventForm(
    val title: String = EMPTY_TEXT,
    val description: String = EMPTY_TEXT,
    val mapsUrl: String = EMPTY_TEXT,
    val capacity: String = EMPTY_TEXT,
    val sport: SportBo? = null,
    val locationQuery: String = EMPTY_TEXT,
    val location: LocationBo? = null,
    val startsAt: Instant? = null,
    val endsAt: Instant? = null,
)
