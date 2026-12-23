package com.sportmate.android.domain.model

import kotlin.time.Instant

data class EventFilterBo(
    val municipalityId: Long? = null,
    val localityId: Long? = null,
    val communityId: Long? = null,
    val provinceId: Long? = null,
    val sportId: Long? = null,
    val organizerType: EventOrganizerType? = null,
    val category: SportCategory? = null,
    val postalCode: String? = null,
    val from: Instant? = null,
    val to: Instant? = null,
    val availableOnly: Boolean? = null,
    val text: String? = null,
    val status: EventStatus? = null,
)
