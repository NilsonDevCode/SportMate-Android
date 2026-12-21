package com.sportmate.android.ui.session

import com.sportmate.android.ui.session.retry.RetryCountdown

import com.sportmate.android.ui.session.retry.AuthOperation

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

private const val NO_SECONDS = 0L
private const val ONE_SECOND = 1L
private const val TWO_SECONDS = 2L
private const val THREE_SECONDS = 3L
private const val FIVE_SECONDS = 5L
private const val ONE_SECOND_MILLIS = 1_000L
private const val TWO_SECONDS_MILLIS = 2_000L
private const val THREE_SECONDS_MILLIS = 3_000L
private const val FIVE_SECONDS_MILLIS = 5_000L
private const val PARTIAL_SECOND_MILLIS = 500L
private const val LAST_MILLISECOND = 1L
private const val NEGATIVE_MILLIS = -1L
private const val FIVE_MINUTES_MILLIS = 300_000L
private const val FIVE_MINUTES_SECONDS = 300L
private const val FOUR_EMISSIONS = 4

@OptIn(ExperimentalCoroutinesApi::class)
class RetryCountdownTest {
    @Test
    fun startsWithServerProvidedDuration() = runTest {
        val countdown = countdown()
        countdown.start(AuthOperation.LOGIN, FIVE_MINUTES_MILLIS)
        assertEquals(FIVE_MINUTES_SECONDS, countdown.remainingSeconds(AuthOperation.LOGIN))
    }

    @Test
    fun roundsUpUntilTheActualDeadline() = runTest {
        val countdown = countdown()
        countdown.start(AuthOperation.LOGIN, ONE_SECOND_MILLIS + PARTIAL_SECOND_MILLIS)
        assertEquals(TWO_SECONDS, countdown.remainingSeconds(AuthOperation.LOGIN))
        advanceTimeBy(ONE_SECOND_MILLIS + PARTIAL_SECOND_MILLIS - LAST_MILLISECOND)
        assertEquals(ONE_SECOND, countdown.remainingSeconds(AuthOperation.LOGIN))
        advanceTimeBy(LAST_MILLISECOND)
        assertEquals(NO_SECONDS, countdown.remainingSeconds(AuthOperation.LOGIN))
    }

    @Test
    fun emitsEachSecondAndEndsAtZero() = runTest {
        val countdown = countdown()
        countdown.start(AuthOperation.LOGIN, THREE_SECONDS_MILLIS)
        assertEquals(
            listOf(THREE_SECONDS, TWO_SECONDS, ONE_SECOND, NO_SECONDS),
            countdown.observe(AuthOperation.LOGIN).take(FOUR_EMISSIONS).toList(),
        )
    }

    @Test
    fun loginAndRegistrationHaveIndependentDeadlines() = runTest {
        val countdown = countdown()
        countdown.start(AuthOperation.LOGIN, FIVE_SECONDS_MILLIS)
        assertEquals(NO_SECONDS, countdown.observe(AuthOperation.REGISTER).first())
        countdown.start(AuthOperation.REGISTER, TWO_SECONDS_MILLIS)
        advanceTimeBy(TWO_SECONDS_MILLIS)
        assertEquals(NO_SECONDS, countdown.remainingSeconds(AuthOperation.REGISTER))
        assertEquals(THREE_SECONDS, countdown.remainingSeconds(AuthOperation.LOGIN))
    }

    @Test
    fun laterDeadlineExtendsTheSameOperation() = runTest {
        val countdown = countdown()
        countdown.start(AuthOperation.REGISTER, THREE_SECONDS_MILLIS)
        advanceTimeBy(ONE_SECOND_MILLIS)
        countdown.start(AuthOperation.REGISTER, FIVE_SECONDS_MILLIS)
        assertEquals(FIVE_SECONDS, countdown.remainingSeconds(AuthOperation.REGISTER))
    }

    @Test
    fun shorterDeadlineDoesNotPrematurelyUnlockOperation() = runTest {
        val countdown = countdown()
        countdown.start(AuthOperation.LOGIN, FIVE_SECONDS_MILLIS)
        countdown.start(AuthOperation.LOGIN, ONE_SECOND_MILLIS)
        assertEquals(FIVE_SECONDS, countdown.remainingSeconds(AuthOperation.LOGIN))
    }

    @Test
    fun invalidDurationDoesNotCreateOrClearExistingBlock() = runTest {
        val countdown = countdown()
        countdown.start(AuthOperation.REGISTER, NO_SECONDS)
        countdown.start(AuthOperation.REGISTER, NEGATIVE_MILLIS)
        assertEquals(NO_SECONDS, countdown.remainingSeconds(AuthOperation.REGISTER))
        countdown.start(AuthOperation.REGISTER, TWO_SECONDS_MILLIS)
        countdown.start(AuthOperation.REGISTER, NEGATIVE_MILLIS)
        assertEquals(TWO_SECONDS, countdown.remainingSeconds(AuthOperation.REGISTER))
    }

    @Test
    fun newObserverReceivesRemainingTimeInsteadOfRestartingCountdown() = runTest {
        val countdown = countdown()
        countdown.start(AuthOperation.LOGIN, FIVE_SECONDS_MILLIS)
        assertEquals(FIVE_SECONDS, countdown.observe(AuthOperation.LOGIN).first())
        advanceTimeBy(THREE_SECONDS_MILLIS)
        assertEquals(TWO_SECONDS, countdown.observe(AuthOperation.LOGIN).first())
        advanceTimeBy(TWO_SECONDS_MILLIS)
        assertEquals(NO_SECONDS, countdown.observe(AuthOperation.LOGIN).first())
    }

    private fun TestScope.countdown() = RetryCountdown { testScheduler.currentTime }
}
