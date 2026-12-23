package com.sportmate.android.domain.model

import kotlin.time.Instant

data class EventCreationBo(
    val sportId: Long,
    val municipalityId: Long,
    val localityId: Long,
    val title: String,
    val description: String,
    val mapsUrl: String,
    val capacity: Int,
    val startsAt: Instant,
    val endsAt: Instant,
)
