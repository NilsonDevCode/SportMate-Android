package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.model.RegistrationBo
import com.sportmate.android.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(registration: RegistrationBo) = repository.register(registration)
}
