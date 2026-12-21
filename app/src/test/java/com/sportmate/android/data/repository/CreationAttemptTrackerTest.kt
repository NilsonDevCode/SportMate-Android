package com.sportmate.android.data.repository

import com.sportmate.android.domain.model.CreationAttempt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CreationAttemptTrackerTest {
    @Test
    fun duplicateAndUncertainAttemptsAreBlockedForSameAccount() {
        val tracker = CreationAttemptTracker()
        assertTrue(tracker.begin(OWNER_A))
        assertFalse(tracker.begin(OWNER_A))
        tracker.acknowledge(OWNER_A)
        assertEquals(CreationAttempt.SENDING, tracker.states.value[OWNER_A])
        tracker.finish(OWNER_A, uncertain = true)
        assertFalse(tracker.begin(OWNER_A))
        assertEquals(CreationAttempt.UNCERTAIN, tracker.states.value[OWNER_A])
        tracker.acknowledge(OWNER_A)
        assertTrue(tracker.begin(OWNER_A))
    }

    @Test
    fun anotherAccountCannotClearOrInheritUncertainAttempt() {
        val tracker = CreationAttemptTracker()
        tracker.begin(OWNER_A)
        tracker.finish(OWNER_A, uncertain = true)
        assertTrue(tracker.begin(OWNER_B))
        tracker.finish(OWNER_B, uncertain = false)
        tracker.acknowledge(OWNER_B)
        assertEquals(mapOf(OWNER_A to CreationAttempt.UNCERTAIN), tracker.states.value)
    }

    @Test
    fun confirmedOrRejectedRequestReleasesGuard() {
        val tracker = CreationAttemptTracker()
        assertTrue(tracker.begin(OWNER_A))
        tracker.finish(OWNER_A, uncertain = false)
        assertTrue(tracker.states.value.isEmpty())
        assertTrue(tracker.begin(OWNER_A))
    }

    private companion object {
        const val OWNER_A = "citizen-a"
        const val OWNER_B = "citizen-b"
    }
}
