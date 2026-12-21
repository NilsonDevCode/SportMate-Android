package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.model.EventRegistrationBo
import com.sportmate.android.domain.repository.RegistrationRepository
import javax.inject.Inject

class RegisterForEventUseCase @Inject constructor(private val repository: RegistrationRepository) {
    suspend operator fun invoke(eventId: String): EventRegistrationBo = repository.register(eventId)
}
