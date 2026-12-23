package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.model.EventHistoryMutation
import com.sportmate.android.domain.model.MAX_HISTORY_SELECTION
import com.sportmate.android.domain.repository.EventHistoryRepository
import javax.inject.Inject

class MutateEventHistoryUseCase @Inject constructor(private val repository: EventHistoryRepository) {
    suspend operator fun invoke(action: EventHistoryMutation) = when (action) {
        is EventHistoryMutation.Delete -> repository.delete(action.eventId)
        is EventHistoryMutation.DeleteMultiple -> {
            require(action.eventIds.size in 1..MAX_HISTORY_SELECTION)
            repository.deleteMultiple(action.eventIds)
        }
        is EventHistoryMutation.Clear -> repository.clear(action.scope)
    }
}
