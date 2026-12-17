package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.repository.GeographyRepository
import javax.inject.Inject

class SearchLocationsUseCase @Inject constructor(private val repository: GeographyRepository) {
    suspend operator fun invoke(query: String, page: Int) = repository.search(query, page)
}
