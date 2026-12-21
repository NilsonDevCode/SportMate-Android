package com.sportmate.android.domain.model

data class ProfileUpdateBo(
    val firstName: String? = null,
    val lastName: String? = null,
    val residence: ResidenceUpdateBo? = null,
)
