package com.sportmate.android.domain.repository

import com.sportmate.android.domain.model.EventRegistrationBo
import com.sportmate.android.domain.model.OwnRegistrationPageBo

interface RegistrationRepository {
    suspend fun getOwnRegistrations(page: Int, size: Int): OwnRegistrationPageBo
    suspend fun register(eventId: String): EventRegistrationBo
    suspend fun cancel(eventId: String)
    suspend fun reconfirm(eventId: String, revision: Long): EventRegistrationBo
}
