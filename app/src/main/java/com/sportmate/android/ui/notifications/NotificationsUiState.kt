package com.sportmate.android.ui.notifications

import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.NotificationBo
import com.sportmate.android.domain.model.NotificationFilter
import com.sportmate.android.domain.usecase.NOTIFICATION_FIRST_PAGE
import com.sportmate.android.ui.notifications.state.NotificationAction
import com.sportmate.android.ui.notifications.state.NotificationLoadState

private const val NO_UNREAD = 0L

data class NotificationsUiState(
    val ownerId: String? = null,
    val filter: NotificationFilter = NotificationFilter.ALL,
    val notifications: List<NotificationBo> = emptyList(),
    val unreadCount: Long? = null,
    val nextPage: Int = NOTIFICATION_FIRST_PAGE,
    val hasMore: Boolean = false,
    val loadState: NotificationLoadState = NotificationLoadState.Loading,
    val operation: NotificationAction? = null,
) {
    val isLoaded: Boolean
        get() = loadState == NotificationLoadState.Empty || loadState == NotificationLoadState.Content
    val error: NetworkFailure.Kind?
        get() = (loadState as? NotificationLoadState.Failure)?.kind
    val requiresRefresh: Boolean get() = loadState is NotificationLoadState.Failure
    val isRetryBlocked: Boolean
        get() = (loadState as? NotificationLoadState.Failure)?.isRetryBlocked == true
    val canRefresh: Boolean get() = ownerId != null && operation == null && !isRetryBlocked
    val canMutate: Boolean get() = canRefresh && isLoaded && !requiresRefresh
    val canLoadMore: Boolean get() = canMutate && hasMore
    val canMarkAll: Boolean get() = canMutate && (unreadCount ?: NO_UNREAD) > NO_UNREAD
}
