package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.repository.EventRepository
import javax.inject.Inject

class GetEventUseCase @Inject constructor(private val repository: EventRepository) {
    suspend operator fun invoke(eventId: String): EventBo = repository.getEvent(eventId)
}
