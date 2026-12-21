package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.repository.RegistrationRepository
import javax.inject.Inject

class CancelRegistrationUseCase @Inject constructor(private val repository: RegistrationRepository) {
    suspend operator fun invoke(eventId: String): Unit = repository.cancel(eventId)
}
