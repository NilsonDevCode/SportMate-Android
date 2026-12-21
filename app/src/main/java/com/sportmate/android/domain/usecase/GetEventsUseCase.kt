package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.model.EventFilterBo
import com.sportmate.android.domain.model.EventPageBo
import com.sportmate.android.domain.repository.EventRepository
import javax.inject.Inject

private const val FIRST_PAGE = 0
private const val DEFAULT_PAGE_SIZE = 50
private const val MAX_PAGE_SIZE = 100
private const val MIN_PAGE_SIZE = 1

class GetEventsUseCase @Inject constructor(private val repository: EventRepository) {
    suspend operator fun invoke(
        filters: EventFilterBo,
        page: Int = FIRST_PAGE,
        size: Int = DEFAULT_PAGE_SIZE,
    ): EventPageBo {
        require(page >= FIRST_PAGE)
        require(size in MIN_PAGE_SIZE..MAX_PAGE_SIZE)
        return repository.getEvents(filters, page, size)
    }
}
