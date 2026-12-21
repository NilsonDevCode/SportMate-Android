package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventUpdateBo
import com.sportmate.android.domain.repository.EventManagementRepository
import javax.inject.Inject

private const val MIN_REVISION = 0L

class UpdateEventUseCase @Inject constructor(private val repository: EventManagementRepository) {
    suspend operator fun invoke(eventId: String, revision: Long, update: EventUpdateBo): EventBo {
        require(revision >= MIN_REVISION)
        return repository.updateEvent(eventId, revision, update)
    }
}
