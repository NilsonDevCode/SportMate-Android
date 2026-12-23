package com.sportmate.android.domain.repository

import com.sportmate.android.domain.model.ParticipantDetailsPageBo

interface ParticipantRepository {
    suspend fun getActiveParticipants(eventId: String, page: Int, size: Int): ParticipantDetailsPageBo
    suspend fun expelParticipant(eventId: String, registrationId: String)
}
