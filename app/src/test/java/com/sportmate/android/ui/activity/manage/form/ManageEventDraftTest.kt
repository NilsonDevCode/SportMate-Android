package com.sportmate.android.ui.activity.manage.form

import com.sportmate.android.R
import com.sportmate.android.ui.activity.ActivityTestFixtures
import kotlin.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ManageEventDraftTest {
    private val original = ActivityTestFixtures.event()
    private val draft = original.toDraft()
    private val now = ActivityTestFixtures.now

    @Test
    fun unchangedCatalogIdsArePreservedWithoutInventingLocation() {
        assertNull(draft.fields.location)
        assertNull(draft.validationError(original, now))
        val update = draft.toUpdate(original).event
        assertEquals(original.sportId, update.sportId)
        assertEquals(original.municipalityId, update.municipalityId)
        assertEquals(original.localityId, update.localityId)
    }

    @Test
    fun changingDateWithAttendeesRequiresReason() {
        val changed = draft.copy(fields = draft.fields.copy(startsAt = Instant.parse("2099-01-16T17:00:00Z"), endsAt = Instant.parse("2099-01-16T18:00:00Z")))
        assertEquals(R.string.manage_reason_required, changed.validationError(original, now))
        val explained = changed.copy(changeReason = "Weather warning")
        assertNull(explained.validationError(original, now))
        assertEquals("Weather warning", explained.toUpdate(original).changeReason)
    }

    @Test
    fun capacityCannotDropBelowOccupiedPlaces() {
        assertEquals(R.string.manage_capacity_occupied, draft.copy(fields = draft.fields.copy(capacity = "2")).validationError(original, now))
        assertNull(draft.copy(fields = draft.fields.copy(capacity = "3")).validationError(original, now))
    }

    @Test
    fun typedLocationMustBeSelectedFromCatalog() {
        val typed = draft.copy(fields = draft.fields.copy(locationQuery = "Torrellano"))
        assertEquals(R.string.create_invalid_location, typed.validationError(original, now))
        val selected = typed.copy(fields = typed.fields.copy(location = ActivityTestFixtures.location), changeReason = "New venue")
        assertNull(selected.validationError(original, now))
        assertEquals(ActivityTestFixtures.location.localityId, selected.toUpdate(original).event.localityId)
    }

    @Test
    fun changeAndCancellationReasonsRespectContractLimits() {
        assertNull(draft.copy(changeReason = "a".repeat(500)).validationError(original, now))
        assertEquals(R.string.manage_invalid_change_reason, draft.copy(changeReason = "a".repeat(501)).validationError(original, now))
        assertEquals(R.string.manage_invalid_cancellation_reason, draft.cancellationError())
        assertNull(draft.copy(cancellationReason = "a".repeat(500)).cancellationError())
        assertEquals(R.string.manage_invalid_cancellation_reason, draft.copy(cancellationReason = "a".repeat(501)).cancellationError())
    }
}
