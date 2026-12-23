package com.sportmate.android.ui.eventform

import com.sportmate.android.R
import com.sportmate.android.domain.model.CANARY_EVENT_ZONE
import com.sportmate.android.domain.model.MAINLAND_EVENT_ZONE
import com.sportmate.android.domain.model.spanishEventZone
import com.sportmate.android.ui.create.CreateEventTestFixtures
import java.util.TimeZone
import kotlin.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EventFormTest {
    private val form = CreateEventTestFixtures.form
    private val now = CreateEventTestFixtures.now

    @Test
    fun validFormAndContractBoundaries() {
        assertNull(form.validationError(now))
        assertNull(form.copy(title = "a".repeat(120), description = "b".repeat(2000), capacity = "1").validationError(now))
    }

    @Test
    fun rejectsMissingOrOversizedText() {
        assertEquals(R.string.create_invalid_title, form.copy(title = " ").validationError(now))
        assertEquals(R.string.create_invalid_title, form.copy(title = "a".repeat(121)).validationError(now))
        assertEquals(R.string.create_invalid_description, form.copy(description = "").validationError(now))
        assertEquals(R.string.create_invalid_description, form.copy(description = "b".repeat(2001)).validationError(now))
    }

    @Test
    fun requiresPositiveSportAndTerritoryIds() {
        assertEquals(R.string.create_invalid_sport, form.copy(sport = null).validationError(now))
        assertEquals(R.string.create_invalid_sport, form.copy(sport = CreateEventTestFixtures.sport.copy(id = 0L)).validationError(now))
        val location = CreateEventTestFixtures.location
        listOf(null, location.copy(localityId = null), location.copy(localityId = 0L), location.copy(municipalityId = 0L)).forEach {
            assertEquals(R.string.create_invalid_location, form.copy(location = it).validationError(now))
        }
    }

    @Test
    fun rejectsInvalidMapsUrls() {
        listOf("", "http://www.google.com/maps", "https://www.google.com.evil.example/maps", "https://user@www.google.com/maps", "https://www.google.com/maps/" + "x".repeat(2048)).forEach {
            assertEquals(R.string.create_invalid_maps, form.copy(mapsUrl = it).validationError(now))
        }
    }

    @Test
    fun capacityMustBePositiveInt32() {
        listOf("", "0", "-1", "1.5", "2147483648").forEach {
            assertEquals(R.string.create_invalid_capacity, form.copy(capacity = it).validationError(now))
        }
        assertNull(form.copy(capacity = Int.MAX_VALUE.toString()).validationError(now))
    }

    @Test
    fun requiresFutureStart() {
        listOf(null, now, Instant.parse("2026-12-20T12:00:00Z")).forEach {
            assertEquals(R.string.create_invalid_start, form.copy(startsAt = it).validationError(now))
        }
    }

    @Test
    fun requiresEndStrictlyAfterStart() {
        listOf(null, form.startsAt, now).forEach {
            assertEquals(R.string.create_invalid_end, form.copy(endsAt = it).validationError(now))
        }
        assertNull(form.validationError(now))
    }

    @Test
    fun mapperPreservesIdsAndInstantAndTrimsText() {
        val result = form.copy(title = "  Football match  ", capacity = " 10 ").toBo()
        assertEquals(1L, result.sportId)
        assertEquals(2L, result.municipalityId)
        assertEquals(3L, result.localityId)
        assertEquals(form.title, result.title)
        assertEquals(form.description, result.description)
        assertEquals(form.mapsUrl, result.mapsUrl)
        assertEquals(10, result.capacity)
        assertEquals(form.startsAt, result.startsAt)
        assertEquals(form.endsAt, result.endsAt)
    }

    @Test
    fun madridWinterAndSummerConvertToUtc() {
        val zone = TimeZone.getTimeZone("Europe/Madrid")
        val winter = Instant.parse("2027-01-15T00:00:00Z").toEpochMilliseconds()
        val summer = Instant.parse("2027-07-15T00:00:00Z").toEpochMilliseconds()
        assertEquals(Instant.parse("2027-01-15T17:30:00Z"), eventStartInstant(winter, 18, 30, zone))
        assertEquals(Instant.parse("2027-07-15T16:30:00Z"), eventStartInstant(summer, 18, 30, zone))
    }

    @Test
    fun rejectsNonexistentLocalTimeDuringSpringTransition() {
        val date = Instant.parse("2027-03-28T00:00:00Z").toEpochMilliseconds()
        assertNull(eventStartInstant(date, 2, 30, TimeZone.getTimeZone("Europe/Madrid")))
    }

    @Test
    fun canaryAndMainlandRepresentDifferentInstantsForSameCivilHour() {
        val date = Instant.parse("2027-01-15T00:00:00Z").toEpochMilliseconds()
        assertEquals(Instant.parse("2027-01-15T18:30:00Z"), eventStartInstant(date, 18, 30, TimeZone.getTimeZone(CANARY_EVENT_ZONE)))
        assertEquals(Instant.parse("2027-01-15T17:30:00Z"), eventStartInstant(date, 18, 30, TimeZone.getTimeZone(MAINLAND_EVENT_ZONE)))
    }

    @Test
    fun rejectsAmbiguousAutumnTimeInBothZones() {
        val date = Instant.parse("2027-10-31T00:00:00Z").toEpochMilliseconds()
        assertNull(eventStartInstant(date, 2, 30, TimeZone.getTimeZone(MAINLAND_EVENT_ZONE)))
        assertNull(eventStartInstant(date, 1, 30, TimeZone.getTimeZone(CANARY_EVENT_ZONE)))
    }

    @Test
    fun spanishGeographyDeterminesEventZoneNotDeviceZone() {
        assertEquals(CANARY_EVENT_ZONE, spanishEventZone("Canarias"))
        assertEquals(MAINLAND_EVENT_ZONE, spanishEventZone("Comunitat Valenciana"))
    }

    @Test
    fun invalidHourIsNotNormalizedIntoAnotherDate() {
        val date = Instant.parse("2027-01-15T00:00:00Z").toEpochMilliseconds()
        assertNull(eventStartInstant(date, 24, 0, TimeZone.getTimeZone(MAINLAND_EVENT_ZONE)))
    }

    @Test
    fun pickerUsesLocalCalendarDateRatherThanUtcDate() {
        val instant = Instant.parse("2027-01-15T23:30:00Z")
        assertEquals(Instant.parse("2027-01-16T00:00:00Z").toEpochMilliseconds(), datePickerMillis(instant, TimeZone.getTimeZone("Europe/Madrid")))
    }
}
