package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.model.EventPageBo
import com.sportmate.android.domain.repository.EventManagementRepository
import javax.inject.Inject

private const val FIRST_PAGE = 0
private const val DEFAULT_PAGE_SIZE = 50
private const val MIN_PAGE_SIZE = 1
private const val MAX_PAGE_SIZE = 100

class GetOwnEventsUseCase @Inject constructor(private val repository: EventManagementRepository) {
    suspend operator fun invoke(page: Int = FIRST_PAGE, size: Int = DEFAULT_PAGE_SIZE): EventPageBo {
        require(page >= FIRST_PAGE)
        require(size in MIN_PAGE_SIZE..MAX_PAGE_SIZE)
        return repository.getOwnEvents(page, size)
    }
}
