package com.sportmate.android.data.repository

import com.sportmate.android.data.mapper.toBo
import com.sportmate.android.data.remote.GeographyApiService
import com.sportmate.android.data.remote.NetworkErrorMapper
import com.sportmate.android.domain.model.LocationSearchBo
import com.sportmate.android.domain.repository.GeographyRepository
import javax.inject.Inject

private const val PAGE_SIZE = 20

class GeographyRepositoryImpl @Inject constructor(
    private val api: GeographyApiService,
    private val network: NetworkErrorMapper,
) : GeographyRepository {
    override suspend fun search(query: String, page: Int): LocationSearchBo = network.call {
        api.search(query, page, PAGE_SIZE).toBo()
    }
}
