package com.sportmate.android.domain.model

data class ResidenceUpdateBo(
    val municipalityId: Long,
    val localityId: Long? = null,
    val postalCode: String? = null,
)
