package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class ParticipantDetailsPageDto(
    val items: List<ParticipantDetailsDto>,
    val page: Int,
    val totalPages: Int,
    val totalElements: Long,
)
