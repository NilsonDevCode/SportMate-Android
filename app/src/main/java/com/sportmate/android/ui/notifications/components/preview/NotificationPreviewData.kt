package com.sportmate.android.ui.notifications.components.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sportmate.android.R
import com.sportmate.android.domain.model.NotificationBo
import com.sportmate.android.domain.model.NotificationType
import com.sportmate.android.ui.notifications.NotificationsUiState
import com.sportmate.android.ui.notifications.state.NotificationLoadState
import kotlin.time.Instant

private const val ID = "preview-notification"
private const val EVENT_ID = "preview-event"
private const val OWNER_ID = "preview-owner"
private const val REVISION = 2L
private const val UNREAD_COUNT = 1L
private const val CREATED_AT = "2027-01-10T12:00:00Z"
private const val PREVIOUS_START = "2027-01-15T12:00:00Z"
private const val NEW_START = "2027-01-16T12:00:00Z"

@Composable
internal fun notificationPreview(): NotificationBo = NotificationBo(
    id = ID,
    eventId = EVENT_ID,
    type = NotificationType.EVENT_CHANGED,
    title = stringResource(R.string.event_preview_title),
    reason = stringResource(R.string.notifications_preview_reason),
    previousStartsAt = Instant.parse(PREVIOUS_START),
    startsAt = Instant.parse(NEW_START),
    eventRevision = REVISION,
    navigable = true,
    createdAt = Instant.parse(CREATED_AT),
)

@Composable
internal fun notificationsPreviewState(): NotificationsUiState = NotificationsUiState(
    ownerId = OWNER_ID,
    notifications = listOf(notificationPreview()),
    unreadCount = UNREAD_COUNT,
    loadState = NotificationLoadState.Content,
)
