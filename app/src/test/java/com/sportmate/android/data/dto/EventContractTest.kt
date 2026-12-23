package com.sportmate.android.data.dto

import com.sportmate.android.data.mapper.toBo
import kotlin.time.Instant
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class EventContractTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val event = json.parseToJsonElement(EVENT).jsonObject

    @Test
    fun validEventMapsToDomain() {
        val result = json.decodeFromJsonElement<EventDto>(event).toBo()
        assertEquals(Instant.parse("2027-01-15T17:00:00Z"), result.startsAt)
        assertEquals(Instant.parse("2027-01-15T18:00:00Z"), result.endsAt)
        assertEquals(8L, result.availablePlaces)
        assertNull(result.organizerUserId)
        assertNull(result.cancellationReason)
    }

    @Test
    fun allRequiredFieldsRejectMissingAndNull() {
        for (field in event.keys - OPTIONAL_FIELDS) {
            assertThrows(field, SerializationException::class.java) {
                json.decodeFromJsonElement<EventDto>(JsonObject(event - field))
            }
            assertThrows(field, SerializationException::class.java) {
                json.decodeFromJsonElement<EventDto>(JsonObject(event + (field to JsonNull)))
            }
        }
    }

    @Test
    fun nullableFieldsAcceptExplicitNullAndOmission() {
        val omitted = json.decodeFromJsonElement<EventDto>(JsonObject(event - OPTIONAL_FIELDS))
        val explicit = json.decodeFromJsonElement<EventDto>(JsonObject(event + OPTIONAL_FIELDS.associateWith { JsonNull }))
        assertNull(omitted.townHallId)
        assertNull(explicit.townHallId)
        assertNull(explicit.organizerUserId)
        assertNull(explicit.cancellationReason)
    }

    @Test
    fun unknownEnumFailsButNewPropertyIsAllowed() {
        assertThrows(SerializationException::class.java) {
            json.decodeFromJsonElement<EventDto>(JsonObject(event + ("status" to JsonPrimitive("UNKNOWN"))))
        }
        assertEquals(json.decodeFromJsonElement<EventDto>(event),
            json.decodeFromJsonElement<EventDto>(JsonObject(event + ("futureProperty" to JsonPrimitive(true)))))
    }

    @Test
    fun pageRequiresMetadata() {
        assertThrows(SerializationException::class.java) {
            json.decodeFromString<EventPageDto>("""{"events":[],"page":0,"totalPages":0}""")
        }
    }

    @Test
    fun sportRequiresKnownCategory() {
        assertThrows(SerializationException::class.java) {
            json.decodeFromString<SportDto>("""{"id":1,"code":"RUN","name":"Running","category":"UNKNOWN","categoryName":"Running"}""")
        }
    }

    companion object {
        private val OPTIONAL_FIELDS = setOf("organizerUserId", "townHallId", "cancellationReason")
        private const val EVENT = """{"id":"00000000-0000-0000-0000-000000000001","organizerType":"MUNICIPAL","organizerName":"Example","sportId":1,"municipalityId":2,"localityId":3,"location":{"municipalityName":"Elche","localityName":"Elche","zoneId":"Europe/Madrid"},"title":"Running","description":"Example","mapsUrl":"https://www.google.com/maps","capacity":20,"occupiedPlaces":12,"availablePlaces":8,"startsAt":"2027-01-15T17:00:00Z","endsAt":"2027-01-15T18:00:00Z","status":"PUBLISHED","revision":1,"townHallId":"00000000-0000-0000-0000-000000000002"}"""
    }
}
