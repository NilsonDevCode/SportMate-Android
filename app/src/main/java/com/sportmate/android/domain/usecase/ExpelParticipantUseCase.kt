package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.repository.ParticipantRepository
import javax.inject.Inject

class ExpelParticipantUseCase @Inject constructor(private val repository: ParticipantRepository) {
    suspend operator fun invoke(eventId: String, registrationId: String) = repository.expelParticipant(eventId, registrationId)
}
