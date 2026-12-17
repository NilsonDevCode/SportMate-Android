package com.sportmate.android.domain.repository

import com.sportmate.android.domain.model.LocationSearchBo

interface GeographyRepository {
    suspend fun search(query: String, page: Int): LocationSearchBo
}
