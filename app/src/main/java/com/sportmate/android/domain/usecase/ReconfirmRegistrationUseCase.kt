package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.model.EventRegistrationBo
import com.sportmate.android.domain.repository.RegistrationRepository
import javax.inject.Inject

private const val MIN_REVISION = 0L

class ReconfirmRegistrationUseCase @Inject constructor(private val repository: RegistrationRepository) {
    suspend operator fun invoke(eventId: String, revision: Long): EventRegistrationBo {
        require(revision >= MIN_REVISION)
        return repository.reconfirm(eventId, revision)
    }
}
