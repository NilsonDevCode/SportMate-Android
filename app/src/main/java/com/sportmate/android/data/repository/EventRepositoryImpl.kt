package com.sportmate.android.data.repository

import com.sportmate.android.data.dto.EventCancellationRequestDto
import com.sportmate.android.data.mapper.toBo
import com.sportmate.android.data.mapper.toDto
import com.sportmate.android.data.remote.EventApiService
import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventCreationBo
import com.sportmate.android.domain.model.EventFilterBo
import com.sportmate.android.domain.model.EventPageBo
import com.sportmate.android.domain.model.EventUpdateBo
import com.sportmate.android.domain.repository.EventCreationRepository
import com.sportmate.android.domain.repository.EventManagementRepository
import com.sportmate.android.domain.repository.EventRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventRepositoryImpl @Inject constructor(
    private val api: EventApiService,
    private val auth: AuthRepositoryImpl,
) : EventRepository, EventCreationRepository, EventManagementRepository {
    override suspend fun createEvent(event: EventCreationBo): EventBo =
        auth.writeAuthenticated { authorization ->
            api.createEvent(authorization, event.toDto()).toBo()
        }

    override suspend fun getEvents(
        filters: EventFilterBo,
        page: Int,
        size: Int,
    ): EventPageBo = auth.readAuthenticated { authorization ->
        api.getEvents(
            authorization = authorization,
            municipalityId = filters.municipalityId,
            localityId = filters.localityId,
            communityId = filters.communityId,
            provinceId = filters.provinceId,
            sportId = filters.sportId,
            organizerType = filters.organizerType?.name,
            category = filters.category?.name,
            postalCode = filters.postalCode,
            from = filters.from?.toString(),
            to = filters.to?.toString(),
            availableOnly = filters.availableOnly,
            text = filters.text,
            page = page,
            size = size,
        ).toBo()
    }

    override suspend fun getEvent(eventId: String): EventBo =
        auth.readAuthenticated { authorization ->
            api.getEvent(authorization, eventId).toBo()
        }

    override suspend fun getOwnEvents(page: Int, size: Int): EventPageBo =
        auth.readAuthenticated { authorization ->
            api.getOwnEvents(authorization, page, size).toBo()
        }

    override suspend fun updateEvent(eventId: String, revision: Long, update: EventUpdateBo): EventBo =
        auth.writeAuthenticated { authorization ->
            api.updateEvent(authorization, eventId, revision, update.toDto()).toBo()
        }

    override suspend fun cancelEvent(eventId: String, reason: String): EventBo =
        auth.writeAuthenticated { authorization ->
            api.cancelEvent(authorization, eventId, EventCancellationRequestDto(reason)).toBo()
        }
}
