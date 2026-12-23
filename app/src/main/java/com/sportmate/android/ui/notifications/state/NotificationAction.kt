package com.sportmate.android.ui.notifications.state

import com.sportmate.android.domain.model.NotificationFilter

sealed interface NotificationAction {
    data class SelectFilter(val filter: NotificationFilter) : NotificationAction
    data class Delete(val notificationId: String) : NotificationAction
    data object DeleteRead : NotificationAction
    data object Refresh : NotificationAction
    data object LoadMore : NotificationAction
    data class MarkRead(val notificationId: String) : NotificationAction
    data object MarkAllRead : NotificationAction
}
