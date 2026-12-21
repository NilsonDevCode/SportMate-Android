package com.sportmate.android.ui.activity

import com.sportmate.android.domain.model.RegistrationBo
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeActivitySession : AuthRepository {
    override val session = MutableStateFlow<SessionState>(SessionState.Authenticated(ActivityTestFixtures.citizen))
    override suspend fun restoreSession() = Unit
    override suspend fun revalidateIfExpired() = Unit
    override suspend fun login(email: String, password: String): Unit = error("Not used")
    override suspend fun register(registration: RegistrationBo): Unit = error("Not used")
    override suspend fun logout() { session.value = SessionState.Unauthenticated() }
    override fun acknowledgeNotice() = Unit
}
