package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class GeographySearchResultDto(
    val type: String,
    val municipalityId: Long,
    val municipalityCode: String,
    val municipalityName: String,
    val localityId: Long? = null,
    val localityCode: String? = null,
    val localityName: String? = null,
    val localityKind: String? = null,
    val parentLocalityName: String? = null,
    val provinceId: Long,
    val provinceName: String,
    val autonomousCommunityId: Long,
    val autonomousCommunityName: String,
    val countryId: Long,
    val countryName: String,
    val postalCodes: List<String>,
)
