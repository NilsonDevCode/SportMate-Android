package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventCreationBo
import com.sportmate.android.domain.repository.EventCreationRepository
import javax.inject.Inject

class CreateEventUseCase @Inject constructor(private val repository: EventCreationRepository) {
    val attempt = repository.creationAttempt
    fun acknowledgeOutcome() = repository.acknowledgeCreationOutcome()

    suspend operator fun invoke(event: EventCreationBo): EventBo = repository.createEvent(event)
}
