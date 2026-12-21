package com.sportmate.android.data.repository

import com.sportmate.android.data.mapper.toBo
import com.sportmate.android.data.remote.AuthenticatedRequestExecutor
import com.sportmate.android.data.remote.RegistrationApiService
import com.sportmate.android.domain.model.EventRegistrationBo
import com.sportmate.android.domain.model.OwnRegistrationPageBo
import com.sportmate.android.domain.repository.RegistrationRepository
import javax.inject.Inject

class RegistrationRepositoryImpl @Inject constructor(
    private val api: RegistrationApiService,
    private val auth: AuthenticatedRequestExecutor,
) : RegistrationRepository {
    override suspend fun getOwnRegistrations(page: Int, size: Int): OwnRegistrationPageBo =
        auth.readAuthenticated { authorization ->
            api.getOwnRegistrations(authorization, page, size).toBo()
        }

    override suspend fun register(eventId: String): EventRegistrationBo =
        auth.writeAuthenticated { authorization -> api.register(authorization, eventId).toBo() }

    override suspend fun cancel(eventId: String) =
        auth.writeAuthenticated { authorization -> api.cancel(authorization, eventId) }

    override suspend fun reconfirm(eventId: String, revision: Long): EventRegistrationBo =
        auth.writeAuthenticated { authorization -> api.reconfirm(authorization, eventId, revision).toBo() }
}
