package com.sportmate.android.ui.session.retry

import android.os.SystemClock
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

private const val NO_REMAINING_TIME = 0L
private const val MILLIS_PER_SECOND = 1_000L
private const val ROUND_UP_SECOND = 1L

@Singleton
class RetryCountdown internal constructor(private val elapsedRealtime: () -> Long) {

    @Inject
    constructor() : this(SystemClock::elapsedRealtime)

    private val deadlines =
        MutableStateFlow<Map<AuthOperation, Long>>(emptyMap())

    fun start(operation: AuthOperation, retryAfterMillis: Long) {
        if (retryAfterMillis <= NO_REMAINING_TIME) return

        val now = elapsedRealtime()
        val deadline = now + retryAfterMillis.coerceAtMost(Long.MAX_VALUE - now)

        deadlines.update { current ->
            current + (
                    operation to maxOf(
                        current[operation] ?: NO_REMAINING_TIME,
                        deadline,
                    )
                    )
        }
    }

    fun remainingSeconds(operation: AuthOperation): Long =
        calculateRemainingSeconds(
            deadlines.value[operation] ?: NO_REMAINING_TIME,
        )

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    fun observe(operation: AuthOperation): Flow<Long> =
        deadlines
            .map { it[operation] ?: NO_REMAINING_TIME }
            .distinctUntilChanged()
            .flatMapLatest { deadline ->
                flow {
                    var remaining = calculateRemainingSeconds(deadline)

                    emit(remaining)

                    while (remaining > NO_REMAINING_TIME) {
                        delay(MILLIS_PER_SECOND)
                        remaining = calculateRemainingSeconds(deadline)
                        emit(remaining)
                    }
                }
            }
            .distinctUntilChanged()

    private fun calculateRemainingSeconds(deadline: Long): Long {
        val remainingMillis =
            (deadline - elapsedRealtime())
                .coerceAtLeast(NO_REMAINING_TIME)

        return remainingMillis / MILLIS_PER_SECOND +
                if (remainingMillis % MILLIS_PER_SECOND > NO_REMAINING_TIME) {
                    ROUND_UP_SECOND
                } else {
                    NO_REMAINING_TIME
                }
    }
}
