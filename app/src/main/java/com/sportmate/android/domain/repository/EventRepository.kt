package com.sportmate.android.domain.repository

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventFilterBo
import com.sportmate.android.domain.model.EventPageBo

interface EventRepository {
    suspend fun getEvents(filters: EventFilterBo, page: Int, size: Int): EventPageBo

    suspend fun getEvent(eventId: String): EventBo
}
