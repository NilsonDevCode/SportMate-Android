package com.sportmate.android.ui.session

import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.ui.session.retry.RetryGate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RetryGateTest {
    @Test
    fun newShorterRetryAfterCannotReduceExistingDeadline() = runTest {
        val gate = RetryGate { testScheduler.currentTime }
        val values = mutableListOf<Boolean>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { gate.blocked.collect { values.add(it) } }
        runCurrent()
        gate.block(NetworkFailure(NetworkFailure.Kind.THROTTLED, retryAfterMillis = 2_000L))
        runCurrent()
        assertTrue(gate.isBlocked())
        advanceTimeBy(500L)
        gate.block(NetworkFailure(NetworkFailure.Kind.THROTTLED, retryAfterMillis = 100L))
        advanceTimeBy(1_499L)
        assertTrue(gate.isBlocked())
        advanceTimeBy(1L)
        runCurrent()
        assertFalse(gate.isBlocked())
        assertEquals(listOf(false, true, false), values)
    }

    @Test
    fun extendedDeadlineCannotBeUnlockedByFirstTimer() = runTest {
        val gate = RetryGate { testScheduler.currentTime }
        val values = mutableListOf<Boolean>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { gate.blocked.collect { values.add(it) } }
        runCurrent()
        gate.block(NetworkFailure(NetworkFailure.Kind.THROTTLED, retryAfterMillis = 1_000L))
        advanceTimeBy(500L)
        gate.block(NetworkFailure(NetworkFailure.Kind.THROTTLED, retryAfterMillis = 2_000L))
        advanceTimeBy(500L)
        runCurrent()
        assertTrue(gate.isBlocked())
        advanceTimeBy(1_500L)
        runCurrent()
        assertFalse(gate.isBlocked())
        assertEquals(listOf(false, true, false), values)
    }
}
