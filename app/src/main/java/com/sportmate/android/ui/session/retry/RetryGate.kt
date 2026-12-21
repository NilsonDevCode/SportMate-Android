package com.sportmate.android.ui.session.retry

import android.os.SystemClock
import com.sportmate.android.domain.model.NetworkFailure
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update

private const val NO_DELAY = 0L

internal class RetryGate(private val nowMillis: () -> Long = SystemClock::elapsedRealtime) {
    private val deadline = MutableStateFlow(NO_DELAY)

    @OptIn(ExperimentalCoroutinesApi::class)
    val blocked: Flow<Boolean> = deadline.flatMapLatest { until ->
        flow {
            var remaining = remainingMillis(until)
            emit(remaining > NO_DELAY)
            while (remaining > NO_DELAY) {
                delay(remaining)
                remaining = remainingMillis(until)
            }
            emit(false)
        }
    }.distinctUntilChanged()

    fun block(failure: NetworkFailure) {
        if (failure.retryAfterMillis <= NO_DELAY) return
        val now = nowMillis()
        val until = now + failure.retryAfterMillis.coerceAtMost(Long.MAX_VALUE - now)
        deadline.update { maxOf(it, until) }
    }

    fun isBlocked(): Boolean = remainingMillis(deadline.value) > NO_DELAY

    private fun remainingMillis(until: Long): Long =
        if (until == NO_DELAY) NO_DELAY else (until - nowMillis()).coerceAtLeast(NO_DELAY)
}
