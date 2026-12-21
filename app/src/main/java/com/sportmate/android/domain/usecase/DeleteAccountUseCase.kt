package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.repository.AccountRepository
import javax.inject.Inject

class DeleteAccountUseCase @Inject constructor(private val repository: AccountRepository) {
    suspend operator fun invoke(currentPassword: String): Unit = repository.deleteAccount(currentPassword)
}
