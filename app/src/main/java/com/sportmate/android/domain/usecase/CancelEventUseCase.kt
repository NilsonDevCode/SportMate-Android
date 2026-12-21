package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.repository.EventManagementRepository
import javax.inject.Inject

class CancelEventUseCase @Inject constructor(private val repository: EventManagementRepository) {
    suspend operator fun invoke(eventId: String, reason: String): EventBo =
        repository.cancelEvent(eventId, reason)
}
