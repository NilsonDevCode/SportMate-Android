package com.sportmate.android.data.repository

import com.sportmate.android.data.dto.GeographySearchResponseDto
import com.sportmate.android.data.remote.GeographyApiService
import com.sportmate.android.data.remote.NetworkErrorMapper
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeographyRepositoryImplTest {
    @Test
    fun forwardsRequestedPageAndPreservesPaginationMetadata() = runTest {
        val api = FakeApi()
        val repository = GeographyRepositoryImpl(api, NetworkErrorMapper(Json))
        val result = repository.search("Elche", 2)
        assertEquals(2, api.requestedPage)
        assertEquals(20, api.requestedSize)
        assertEquals(2, result.page)
        assertTrue(result.hasMore)
    }

    private class FakeApi : GeographyApiService {
        var requestedPage = -1
        var requestedSize = -1

        override suspend fun search(query: String, page: Int, size: Int): GeographySearchResponseDto {
            requestedPage = page
            requestedSize = size
            return GeographySearchResponseDto(emptyList(), page, size, true)
        }
    }
}
