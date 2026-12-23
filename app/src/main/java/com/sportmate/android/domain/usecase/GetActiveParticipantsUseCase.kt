package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.repository.ParticipantRepository
import javax.inject.Inject

class GetActiveParticipantsUseCase @Inject constructor(private val repository: ParticipantRepository) {
    suspend operator fun invoke(eventId: String, page: Int, size: Int) = repository.getActiveParticipants(eventId, page, size)
}
