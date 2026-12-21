package com.sportmate.android.domain.model

const val MAINLAND_EVENT_ZONE = "Europe/Madrid"
const val CANARY_EVENT_ZONE = "Atlantic/Canary"
private const val CANARY_COMMUNITY = "Canarias"

/** Geography search has no zoneId in its current contract; Spain has these two civil zones. */
internal fun spanishEventZone(communityName: String): String =
    if (communityName.trim().equals(CANARY_COMMUNITY, ignoreCase = true)) CANARY_EVENT_ZONE else MAINLAND_EVENT_ZONE
