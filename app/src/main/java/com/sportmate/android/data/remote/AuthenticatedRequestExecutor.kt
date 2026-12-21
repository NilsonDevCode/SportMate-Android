package com.sportmate.android.data.remote

import com.sportmate.android.domain.model.SessionState
import kotlinx.coroutines.flow.StateFlow

/** Internal application transport boundary; never exposes raw tokens to the domain. */
interface AuthenticatedRequestExecutor {
    val session: StateFlow<SessionState>
    suspend fun <T> readAuthenticated(request: suspend (String) -> T): T
    suspend fun <T> writeAuthenticated(request: suspend (String) -> T): T
}
