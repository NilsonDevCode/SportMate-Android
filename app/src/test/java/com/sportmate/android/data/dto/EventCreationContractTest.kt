package com.sportmate.android.data.dto

import com.sportmate.android.data.mapper.toDto
import com.sportmate.android.ui.create.CreateEventTestFixtures
import com.sportmate.android.ui.eventform.toBo
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test

class EventCreationContractTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val required = setOf("sportId", "municipalityId", "localityId", "title", "description", "mapsUrl", "capacity", "startsAt", "endsAt")
    private val request = CreateEventTestFixtures.form.toBo().toDto()
    private val payload = json.parseToJsonElement(json.encodeToString(EventRequestDto.serializer(), request)).jsonObject

    @Test
    fun serializesExactlyRequiredCreationFieldsWithoutOrganizerOrRevision() {
        assertEquals(required, payload.keys)
        assertEquals("2099-01-15T17:00:00Z", payload.getValue("startsAt").jsonPrimitive.content)
        assertEquals("2099-01-15T18:00:00Z", payload.getValue("endsAt").jsonPrimitive.content)
        assertEquals(request, json.decodeFromString<EventRequestDto>(payload.toString()))
    }

    @Test
    fun rejectsEveryMissingRequiredField() {
        required.forEach { field -> assertRejected(JsonObject(payload - field), field) }
    }

    @Test
    fun rejectsNullForEveryRequiredField() {
        required.forEach { field -> assertRejected(JsonObject(payload + (field to JsonNull)), field) }
    }

    @Test
    fun optionalChangeReasonMayBeAbsentOrNull() {
        assertNull(json.decodeFromString<EventRequestDto>(payload.toString()).changeReason)
        assertNull(json.decodeFromString<EventRequestDto>(JsonObject(payload + ("changeReason" to JsonNull)).toString()).changeReason)
    }

    private fun assertRejected(payload: JsonObject, field: String) {
        try {
            json.decodeFromString<EventRequestDto>(payload.toString())
            fail("Expected serialization failure for $field")
        } catch (_: SerializationException) {
            // Required fields cannot be omitted or null.
        }
    }
}
