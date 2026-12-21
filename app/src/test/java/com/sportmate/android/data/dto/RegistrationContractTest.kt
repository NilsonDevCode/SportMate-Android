package com.sportmate.android.data.dto

import com.sportmate.android.data.mapper.toBo
import com.sportmate.android.domain.model.RegistrationStatus
import kotlin.time.Instant
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class RegistrationContractTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val payload = """{"id":"00000000-0000-0000-0000-000000000001","eventId":"00000000-0000-0000-0000-000000000002","status":"PENDING_RECONFIRMATION","registeredAt":"2026-12-01T10:00:00Z","updatedAt":"2026-12-02T10:00:00Z","reconfirmationRevision":3}"""

    @Test
    fun mapsRequiredFieldsAndOptionalRevision() {
        val result = json.decodeFromString<RegistrationDto>(payload).toBo()
        assertEquals(RegistrationStatus.PENDING_RECONFIRMATION, result.status)
        assertEquals(3L, result.reconfirmationRevision)
        assertEquals(Instant.parse("2026-12-01T10:00:00Z"), result.registeredAt)
        assertNull(result.userId)
    }

    @Test
    fun optionalFieldsAcceptExplicitNull() {
        val value = payload.replace("\"reconfirmationRevision\":3", "\"reconfirmationRevision\":null,\"userId\":null")
        val result = json.decodeFromString<RegistrationDto>(value)
        assertNull(result.reconfirmationRevision)
        assertNull(result.userId)
    }

    @Test(expected = SerializationException::class)
    fun missingStatusIsRejected() {
        json.decodeFromString<RegistrationDto>(payload.replace("\"status\":\"PENDING_RECONFIRMATION\",", ""))
    }

    @Test(expected = SerializationException::class)
    fun nullRequiredStatusIsRejected() {
        json.decodeFromString<RegistrationDto>(payload.replace("\"PENDING_RECONFIRMATION\"", "null"))
    }

    @Test(expected = SerializationException::class)
    fun unknownStatusIsRejected() {
        json.decodeFromString<RegistrationDto>(payload.replace("PENDING_RECONFIRMATION", "UNKNOWN"))
    }

    @Test
    fun ownPagePreservesPaginationAndItems() {
        val page = json.decodeFromString<OwnRegistrationPageDto>(
            """{"items":[$payload],"page":0,"totalPages":1,"totalElements":1}""",
        ).toBo()
        assertEquals(1L, page.totalElements)
        assertEquals(RegistrationStatus.PENDING_RECONFIRMATION, page.items.single().status)
        assertFalse(page.hasMore)
    }
}
