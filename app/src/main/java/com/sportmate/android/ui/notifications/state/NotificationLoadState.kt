package com.sportmate.android.ui.notifications.state

import com.sportmate.android.domain.model.NetworkFailure

sealed interface NotificationLoadState {
    data object Loading : NotificationLoadState
    data object Empty : NotificationLoadState
    data object Content : NotificationLoadState
    data class Failure(val kind: NetworkFailure.Kind, val isRetryBlocked: Boolean) : NotificationLoadState
}
