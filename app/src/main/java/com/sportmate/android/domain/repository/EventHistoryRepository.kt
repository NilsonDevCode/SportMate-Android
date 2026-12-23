package com.sportmate.android.domain.repository

import com.sportmate.android.domain.model.EventHistoryScope
import com.sportmate.android.domain.model.EventPageBo

interface EventHistoryRepository {
    suspend fun getHistory(scope: EventHistoryScope, page: Int, size: Int): EventPageBo
    suspend fun delete(eventId: String)
    suspend fun deleteMultiple(eventIds: Set<String>)
    suspend fun clear(scope: EventHistoryScope)
}
