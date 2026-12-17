package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.repository.AuthRepository
import javax.inject.Inject

class SessionUseCase @Inject constructor(private val repository: AuthRepository) {
    val session = repository.session
    suspend fun restore() = repository.restoreSession()
    suspend fun revalidateIfExpired() = repository.revalidateIfExpired()
    suspend fun logout() = repository.logout()
    fun acknowledgeNotice() = repository.acknowledgeNotice()
}
