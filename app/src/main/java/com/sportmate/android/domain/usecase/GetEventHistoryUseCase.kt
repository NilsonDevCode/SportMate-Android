package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.model.EventHistoryScope
import com.sportmate.android.domain.repository.EventHistoryRepository
import javax.inject.Inject

class GetEventHistoryUseCase @Inject constructor(private val repository: EventHistoryRepository) {
    suspend operator fun invoke(scope: EventHistoryScope, page: Int, size: Int) = repository.getHistory(scope, page, size)
}
