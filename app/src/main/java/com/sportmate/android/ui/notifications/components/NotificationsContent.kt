package com.sportmate.android.ui.notifications.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.notifications.NotificationsUiState
import com.sportmate.android.ui.notifications.components.preview.notificationsPreviewState
import com.sportmate.android.ui.notifications.state.NotificationAction

@Composable
internal fun NotificationsContent(
    state: NotificationsUiState,
    onAction: (NotificationAction) -> Unit,
    onEvent: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(dimensionResource(R.dimen.screen_horizontal_padding)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_m)),
    ) {
        item { NotificationControls(state, onAction) }
        item { NotificationStatus(state) }
        items(state.notifications, key = { it.id }) { notification ->
            NotificationCard(
                notification = notification,
                canMarkRead = state.canMutate,
                onMarkRead = { onAction(NotificationAction.MarkRead(notification.id)) },
                onOpenEvent = { if (notification.navigable) onEvent(notification.eventId) },
                onDelete = { onAction(NotificationAction.Delete(notification.id)) },
            )
        }
        if (state.hasMore) {
            item {
                OutlinedButton(
                    onClick = { onAction(NotificationAction.LoadMore) },
                    enabled = state.canLoadMore,
                ) { Text(stringResource(R.string.notifications_load_more)) }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationsContentPreview() {
    SportMateTheme { NotificationsContent(notificationsPreviewState(), {}, {}) }
}
