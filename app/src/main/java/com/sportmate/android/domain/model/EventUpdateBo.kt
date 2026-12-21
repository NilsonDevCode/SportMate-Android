package com.sportmate.android.domain.model

data class EventUpdateBo(
    val event: EventCreationBo,
    val changeReason: String?,
)
