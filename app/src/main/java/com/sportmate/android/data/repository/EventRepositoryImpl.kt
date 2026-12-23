package com.sportmate.android.data.repository

import com.sportmate.android.data.dto.EventCancellationRequestDto
import com.sportmate.android.data.mapper.toBo
import com.sportmate.android.data.mapper.toDto
import com.sportmate.android.data.remote.AuthenticatedRequestExecutor
import com.sportmate.android.data.remote.EventApiService
import com.sportmate.android.domain.model.CreationAttempt
import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventCreationBo
import com.sportmate.android.domain.model.EventFilterBo
import com.sportmate.android.domain.model.EventPageBo
import com.sportmate.android.domain.model.EventUpdateBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.domain.model.isMutationOutcomeUncertain
import com.sportmate.android.domain.repository.EventCreationRepository
import com.sportmate.android.domain.repository.EventManagementRepository
import com.sportmate.android.domain.repository.EventRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

@Singleton
class EventRepositoryImpl @Inject constructor(
    private val api: EventApiService,
    private val auth: AuthenticatedRequestExecutor,
) : EventRepository, EventCreationRepository, EventManagementRepository {
    private val creation = CreationAttemptTracker()

    override val creationAttempt: Flow<CreationAttempt> = combine(auth.session, creation.states) { session, attempts ->
        val ownerId = (session as? SessionState.Authenticated)?.citizen?.id
        attempts[ownerId] ?: CreationAttempt.IDLE
    }.distinctUntilChanged()

    override fun acknowledgeCreationOutcome() {
        currentOwner()?.let(creation::acknowledge)
    }

    override suspend fun createEvent(event: EventCreationBo): EventBo {
        val owner = currentOwner() ?: throw NetworkFailure(NetworkFailure.Kind.UNAUTHORIZED)
        if (!creation.begin(owner)) throw NetworkFailure(NetworkFailure.Kind.CONFLICT)
        var uncertain = true
        try {
            val created = auth.writeAuthenticated { authorization ->
                if (currentOwner() != owner) throw NetworkFailure(NetworkFailure.Kind.UNAUTHORIZED)
                api.createEvent(authorization, event.toDto()).toBo()
            }
            uncertain = false
            return created
        } catch (failure: NetworkFailure) {
            uncertain = failure.kind.isMutationOutcomeUncertain()
            throw failure
        } finally {
            // Cancellation after dispatch may hide an otherwise successful response.
            creation.finish(owner, uncertain)
        }
    }

    private fun currentOwner(): String? =
        (auth.session.value as? SessionState.Authenticated)?.citizen?.id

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
            status = filters.status?.name,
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
