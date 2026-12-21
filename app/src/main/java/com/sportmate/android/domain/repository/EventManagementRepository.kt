package com.sportmate.android.domain.repository

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventPageBo
import com.sportmate.android.domain.model.EventUpdateBo

interface EventManagementRepository {
    suspend fun getOwnEvents(page: Int, size: Int): EventPageBo
    suspend fun updateEvent(eventId: String, revision: Long, update: EventUpdateBo): EventBo
    suspend fun cancelEvent(eventId: String, reason: String): EventBo
}
