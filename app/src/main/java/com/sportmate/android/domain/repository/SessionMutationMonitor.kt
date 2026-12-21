package com.sportmate.android.domain.repository

import kotlinx.coroutines.flow.StateFlow

interface SessionMutationMonitor {
    val mutationInProgress: StateFlow<Boolean>
}
