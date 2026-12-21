package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.ProfileUpdateBo
import com.sportmate.android.domain.repository.AccountRepository
import javax.inject.Inject

class UpdateProfileUseCase @Inject constructor(private val repository: AccountRepository) {
    suspend operator fun invoke(profile: ProfileUpdateBo): CitizenBo = repository.updateProfile(profile)
}
