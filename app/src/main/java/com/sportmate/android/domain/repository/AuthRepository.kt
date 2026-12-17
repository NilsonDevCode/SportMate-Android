package com.sportmate.android.domain.repository

import com.sportmate.android.domain.model.RegistrationBo
import com.sportmate.android.domain.model.SessionState
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val session: StateFlow<SessionState>
    suspend fun restoreSession()
    suspend fun revalidateIfExpired()
    suspend fun login(email: String, password: String)
    suspend fun register(registration: RegistrationBo)
    suspend fun logout()
    fun acknowledgeNotice()
}
