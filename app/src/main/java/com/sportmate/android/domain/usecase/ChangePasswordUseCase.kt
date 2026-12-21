package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.model.PasswordChangeBo
import com.sportmate.android.domain.repository.AccountRepository
import javax.inject.Inject

class ChangePasswordUseCase @Inject constructor(private val repository: AccountRepository) {
    suspend operator fun invoke(password: PasswordChangeBo): Unit = repository.changePassword(password)
}
