package com.sportmate.android.domain.repository

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventCreationBo

interface EventCreationRepository {
    suspend fun createEvent(event: EventCreationBo): EventBo
}
