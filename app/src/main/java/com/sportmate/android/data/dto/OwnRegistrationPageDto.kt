package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class OwnRegistrationPageDto(
    val items: List<RegistrationDto>,
    val page: Int,
    val totalPages: Int,
    val totalElements: Long,
)
