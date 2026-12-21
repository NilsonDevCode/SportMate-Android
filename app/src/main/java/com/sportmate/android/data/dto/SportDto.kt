package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class SportDto(
    val id: Long,
    val code: String,
    val name: String,
    val category: SportCategoryEnum,
    val categoryName: String,
)
