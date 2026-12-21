package com.sportmate.android.ui.notifications.state

sealed interface NotificationAction {
    data object Refresh : NotificationAction
    data object LoadMore : NotificationAction
    data class MarkRead(val notificationId: String) : NotificationAction
    data object MarkAllRead : NotificationAction
}
