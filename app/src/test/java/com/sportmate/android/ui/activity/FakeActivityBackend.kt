package com.sportmate.android.ui.activity

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventFilterBo
import com.sportmate.android.domain.model.EventPageBo
import com.sportmate.android.domain.model.EventRegistrationBo
import com.sportmate.android.domain.model.EventUpdateBo
import com.sportmate.android.domain.model.LocationSearchBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.OwnRegistrationPageBo
import com.sportmate.android.domain.model.SportBo
import com.sportmate.android.domain.repository.EventManagementRepository
import com.sportmate.android.domain.repository.EventRepository
import com.sportmate.android.domain.repository.GeographyRepository
import com.sportmate.android.domain.repository.RegistrationRepository
import com.sportmate.android.domain.repository.SportRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation

internal class FakeActivityBackend : EventManagementRepository, EventRepository, RegistrationRepository, SportRepository, GeographyRepository {
    data class UpdateCall(val eventId: String, val revision: Long, val update: EventUpdateBo)
    data class CancelCall(val eventId: String, val reason: String)

    var ownEvents = listOf(ActivityTestFixtures.event())
    var registrations = emptyList<EventRegistrationBo>()
    val details = mutableMapOf(ownEvents.single().id to ownEvents.single())
    val ownPages = mutableListOf<Int>()
    val registrationPages = mutableListOf<Int>()
    val updates = mutableListOf<UpdateCall>()
    val cancellations = mutableListOf<CancelCall>()
    val locationQueries = mutableListOf<String>()
    var writeResponse: EventBo? = null
    var writeFailure: NetworkFailure? = null
    var writeRelease: CompletableDeferred<Unit>? = null
    var suspendLocationQuery: String? = null
    var locationCancelled = false
    var suspendDetailId: String? = null
    var detailCancelled = false

    override suspend fun getOwnEvents(page: Int, size: Int): EventPageBo {
        ownPages.add(page)
        return EventPageBo(slice(ownEvents, page, size), page, pages(ownEvents.size, size), ownEvents.size.toLong())
    }

    override suspend fun getOwnRegistrations(page: Int, size: Int): OwnRegistrationPageBo {
        registrationPages.add(page)
        return OwnRegistrationPageBo(slice(registrations, page, size), page, pages(registrations.size, size), registrations.size.toLong())
    }

    override suspend fun getEvent(eventId: String): EventBo {
        if (suspendDetailId == eventId) {
            try { awaitCancellation() } finally { detailCancelled = true }
        }
        return details[eventId] ?: throw NetworkFailure(NetworkFailure.Kind.NOT_FOUND, status = 404)
    }

    override suspend fun updateEvent(eventId: String, revision: Long, update: EventUpdateBo): EventBo {
        updates.add(UpdateCall(eventId, revision, update))
        return mutationResponse()
    }

    override suspend fun cancelEvent(eventId: String, reason: String): EventBo {
        cancellations.add(CancelCall(eventId, reason))
        return mutationResponse()
    }

    private suspend fun mutationResponse(): EventBo {
        writeRelease?.await()
        writeFailure?.let { throw it }
        return requireNotNull(writeResponse) { "Test must provide the simulated server response" }
    }

    override suspend fun search(query: String, page: Int): LocationSearchBo {
        locationQueries.add(query)
        if (query == suspendLocationQuery) {
            try { awaitCancellation() } finally { locationCancelled = true }
        }
        return LocationSearchBo(listOf(ActivityTestFixtures.location), false, page)
    }

    override suspend fun getSports(): List<SportBo> = listOf(ActivityTestFixtures.sport)
    override suspend fun getEvents(filters: EventFilterBo, page: Int, size: Int): EventPageBo = error("Not used")
    override suspend fun register(eventId: String): EventRegistrationBo = error("Not used")
    override suspend fun cancel(eventId: String): Unit = error("Not used")
    override suspend fun reconfirm(eventId: String, revision: Long): EventRegistrationBo = error("Not used")

    private fun <T> slice(items: List<T>, page: Int, size: Int): List<T> = items.drop(page * size).take(size)
    private fun pages(total: Int, size: Int): Int = (total + size - 1) / size
}
