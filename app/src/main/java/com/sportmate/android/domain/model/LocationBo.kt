package com.sportmate.android.domain.model

data class LocationBo(
    val municipalityId: Long,
    val municipalityName: String,
    val localityId: Long?,
    val localityName: String?,
    val provinceName: String,
    val postalCodes: List<String>,
    val zoneId: String = MAINLAND_EVENT_ZONE,
)
