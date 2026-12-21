package com.sportmate.android.domain.model

data class SportBo(
    val id: Long,
    val code: String,
    val name: String,
    val category: SportCategory,
    val categoryName: String,
)
