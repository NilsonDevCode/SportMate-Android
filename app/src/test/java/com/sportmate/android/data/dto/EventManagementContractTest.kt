package com.sportmate.android.data.dto

import com.sportmate.android.data.mapper.toDto
import com.sportmate.android.data.remote.EventApiService
import com.sportmate.android.ui.activity.ActivityTestFixtures
import com.sportmate.android.ui.activity.manage.form.toDraft
import com.sportmate.android.ui.activity.manage.form.toUpdate
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

class EventManagementContractTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun cancellationBodyContainsOnlyRequiredReason() {
        val encoded = json.encodeToString(EventCancellationRequestDto("Weather warning"))
        assertEquals(setOf("reason"), json.parseToJsonElement(encoded).jsonObject.keys)
        assertEquals("Weather warning", json.decodeFromString<EventCancellationRequestDto>(encoded).reason)
    }

    @Test(expected = SerializationException::class)
    fun cancellationWithoutReasonFailsDeserialization() {
        json.decodeFromString<EventCancellationRequestDto>("{}")
    }

    @Test(expected = SerializationException::class)
    fun nullCancellationReasonFailsDeserialization() {
        json.decodeFromString<EventCancellationRequestDto>("""{"reason":null}""")
    }

    @Test
    fun updateBodyMatchesOpenApiAndRevisionIsNotInBody() {
        val original = ActivityTestFixtures.event()
        val update = original.toDraft().copy(changeReason = "Weather warning").toUpdate(original)
        val dto = update.toDto()
        val encoded = json.parseToJsonElement(json.encodeToString(dto)).jsonObject
        assertEquals(setOf("sportId", "municipalityId", "localityId", "title", "description", "mapsUrl", "capacity", "startsAt", "endsAt", "changeReason"), encoded.keys)
        assertEquals(original.startsAt.toString(), dto.startsAt)
        assertEquals(original.endsAt.toString(), dto.endsAt)
        assertEquals("Weather warning", dto.changeReason)
        assertFalse("revision" in encoded)
        assertFalse("organizerUserId" in encoded)
    }

    @Test
    fun optionalChangeReasonIsNotInvented() {
        val event = ActivityTestFixtures.event()
        val encoded = json.parseToJsonElement(json.encodeToString(event.toDraft().toUpdate(event).toDto())).jsonObject
        assertFalse("changeReason" in encoded)
    }

    @Test
    fun discoveryExposesServerStatusFilter() {
        val method = EventApiService::class.java.methods.single { it.name == "getEvents" }
        val queries = method.parameterAnnotations.flatMap { it.toList() }.filterIsInstance<retrofit2.http.Query>()
        assertEquals(1, queries.count { it.value == "status" })
    }

    @Test
    fun retrofitUsesActualRoutesAndRevisionQuery() {
        val methods = EventApiService::class.java.methods.associateBy { it.name }
        val own = requireNotNull(methods["getOwnEvents"])
        val update = requireNotNull(methods["updateEvent"])
        val cancel = requireNotNull(methods["cancelEvent"])
        assertEquals("api/v1/events/mine", own.getAnnotation(GET::class.java)?.value)
        assertEquals("api/v1/events/{eventId}", update.getAnnotation(PUT::class.java)?.value)
        assertEquals("api/v1/events/{eventId}/cancellation", cancel.getAnnotation(POST::class.java)?.value)
        val parameters = update.parameterAnnotations.flatMap { it.toList() }
        assertTrue(parameters.filterIsInstance<Query>().any { it.value == "revision" })
        assertTrue(parameters.any { it is Body })
    }
}
