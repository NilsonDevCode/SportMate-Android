package com.sportmate.android.ui.notifications.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.domain.model.NotificationFilter
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.notifications.NotificationsUiState
import com.sportmate.android.ui.notifications.components.preview.notificationsPreviewState
import com.sportmate.android.ui.notifications.state.NotificationAction

@Composable
internal fun NotificationControls(state: NotificationsUiState, onAction: (NotificationAction) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
        Text(
            text = state.unreadCount?.let { stringResource(R.string.notifications_count, it) }
                ?: stringResource(R.string.notifications_count_unknown),
            style = MaterialTheme.typography.titleLarge,
        )
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onAction(NotificationAction.Refresh) },
            enabled = state.canRefresh,
        ) { Text(stringResource(R.string.notifications_refresh)) }
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onAction(NotificationAction.MarkAllRead) },
            enabled = state.canMarkAll,
        ) { Text(stringResource(R.string.notifications_mark_all)) }
        NotificationFilter.entries.forEach { filter ->
            FilterChip(
                selected = state.filter == filter,
                onClick = { onAction(NotificationAction.SelectFilter(filter)) },
                enabled = state.canRefresh,
                label = { Text(stringResource(when (filter) {
                    NotificationFilter.ALL -> R.string.notifications_filter_all
                    NotificationFilter.READ -> R.string.notifications_read
                    NotificationFilter.UNREAD -> R.string.notifications_unread
                })) },
            )
        }
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onAction(NotificationAction.DeleteRead) },
            enabled = state.canMutate,
        ) { Text(stringResource(R.string.notifications_delete_read)) }
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationControlsPreview() {
    SportMateTheme { NotificationControls(notificationsPreviewState(), {}) }
}
