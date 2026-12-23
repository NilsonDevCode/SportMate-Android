package com.sportmate.android.domain.model

data class ParticipantDetailsPageBo(
    val items: List<ParticipantDetailsBo>,
    val page: Int,
    val totalPages: Int,
    val totalElements: Long,
)
