package com.sportmate.android.domain.usecase

import com.sportmate.android.domain.repository.SessionMutationMonitor
import javax.inject.Inject

class ObserveSessionMutationUseCase @Inject constructor(monitor: SessionMutationMonitor) {
    val inProgress = monitor.mutationInProgress
}
