package com.sportmate.android.data.repository

import com.sportmate.android.data.dto.EventBulkDeleteRequestDto
import com.sportmate.android.data.dto.EventHistoryClearRequestDto
import com.sportmate.android.data.mapper.toBo
import com.sportmate.android.data.remote.AuthenticatedRequestExecutor
import com.sportmate.android.data.remote.EventApiService
import com.sportmate.android.domain.model.EventHistoryScope
import com.sportmate.android.domain.model.EventPageBo
import com.sportmate.android.domain.repository.EventHistoryRepository
import javax.inject.Inject

class EventHistoryRepositoryImpl @Inject constructor(
    private val api: EventApiService,
    private val auth: AuthenticatedRequestExecutor,
) : EventHistoryRepository {
    override suspend fun getHistory(scope: EventHistoryScope, page: Int, size: Int): EventPageBo =
        auth.readAuthenticated { authorization ->
            api.getHistory(authorization, scope.takeUnless { it == EventHistoryScope.ALL }?.name, page, size).toBo()
        }

    override suspend fun delete(eventId: String) = auth.writeAuthenticated { authorization ->
        api.deleteHistoricalEvent(authorization, eventId)
    }

    override suspend fun deleteMultiple(eventIds: Set<String>) = auth.writeAuthenticated { authorization ->
        api.bulkDeleteHistory(authorization, EventBulkDeleteRequestDto(eventIds.toList()))
    }

    override suspend fun clear(scope: EventHistoryScope) = auth.writeAuthenticated { authorization ->
        api.clearHistory(authorization, EventHistoryClearRequestDto(scope.name))
    }
}
