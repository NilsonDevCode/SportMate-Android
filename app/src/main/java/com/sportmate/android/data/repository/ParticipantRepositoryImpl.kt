package com.sportmate.android.data.repository

import com.sportmate.android.data.mapper.toBo
import com.sportmate.android.data.remote.AuthenticatedRequestExecutor
import com.sportmate.android.data.remote.RegistrationApiService
import com.sportmate.android.domain.model.ParticipantDetailsPageBo
import com.sportmate.android.domain.repository.ParticipantRepository
import javax.inject.Inject

class ParticipantRepositoryImpl @Inject constructor(
    private val api: RegistrationApiService,
    private val auth: AuthenticatedRequestExecutor,
) : ParticipantRepository {
    override suspend fun getActiveParticipants(eventId: String, page: Int, size: Int): ParticipantDetailsPageBo =
        auth.readAuthenticated { authorization -> api.getActiveParticipants(authorization, eventId, page, size).toBo() }

    override suspend fun expelParticipant(eventId: String, registrationId: String) =
        auth.writeAuthenticated { authorization -> api.expelParticipant(authorization, eventId, registrationId) }
}
