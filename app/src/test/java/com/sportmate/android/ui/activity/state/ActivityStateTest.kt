package com.sportmate.android.ui.activity.state

import com.sportmate.android.domain.model.EventStatus
import com.sportmate.android.domain.model.RegistrationStatus
import com.sportmate.android.ui.activity.ActivityTestFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityStateTest {
    private val event = ActivityTestFixtures.event()
    private val now = ActivityTestFixtures.now

    @Test
    fun historyUsesAuthoritativeBackendStatus() {
        assertFalse(event.isHistorical(now))
        assertFalse(event.copy(startsAt = ActivityTestFixtures.past, status = EventStatus.IN_PROGRESS).isHistorical(now))
        assertTrue(event.copy(status = EventStatus.COMPLETED).isHistorical(now))
        assertTrue(event.copy(status = EventStatus.CANCELLED).isHistorical(now))
        val registration = ActivityTestFixtures.registration(event)
        assertFalse(ActivityRegistrationRow(registration, null).isHistorical(now))
        assertTrue(ActivityRegistrationRow(registration.copy(status = RegistrationStatus.CANCELLED), null).isHistorical(now))
    }

    @Test
    fun organizerAutomaticRegistrationIsNotDuplicated() {
        val row = ActivityRegistrationRow(ActivityTestFixtures.registration(event), event)
        assertTrue(row.isOrganizerRegistration(ActivityTestFixtures.CITIZEN_ID))
        assertFalse(row.isOrganizerRegistration(ActivityTestFixtures.OTHER_ID))
        assertFalse(row.copy(event = null).isOrganizerRegistration(ActivityTestFixtures.CITIZEN_ID))
    }

    @Test
    fun mergedPageKeepsLatestServerVersionWithoutDuplicates() {
        val updated = event.copy(title = "Updated title", revision = 5L)
        val other = ActivityTestFixtures.event(2L)
        assertEquals(listOf(updated, other), listOf(event).mergePage(listOf(updated, other)) { it.id })
    }
}
