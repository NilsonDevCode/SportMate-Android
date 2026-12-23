package com.sportmate.android.ui.notifications.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.NotificationBo
import com.sportmate.android.domain.model.NotificationType
import com.sportmate.android.ui.notifications.components.preview.notificationPreview

@Composable
internal fun NotificationCard(
    notification: NotificationBo,
    canMarkRead: Boolean,
    onMarkRead: () -> Unit,
    onOpenEvent: () -> Unit,
    onDelete: () -> Unit = {},
) {
    val titleRes = when (notification.type) {
        NotificationType.EVENT_CHANGED -> R.string.notifications_event_changed
        NotificationType.EVENT_CANCELLED -> R.string.notifications_event_cancelled
        NotificationType.PARTICIPANT_EXPELLED -> R.string.notifications_expelled
    }
    val container = if (notification.isUnread) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerLow
    val content = if (notification.isUnread) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurface
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = container, contentColor = content),
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.card_padding)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs)),
        ) {
            Text(
                stringResource(titleRes),
                style = MaterialTheme.typography.labelLarge,
            )
            Text(notification.title, style = MaterialTheme.typography.titleLarge)
            Text(stringResource(if (notification.isUnread) R.string.notifications_unread else R.string.notifications_read))
            NotificationDetails(notification)
            if (notification.navigable) {
                TextButton(onClick = onOpenEvent, enabled = canMarkRead) { Text(stringResource(R.string.notifications_open_event)) }
            } else {
                Text(stringResource(R.string.notifications_event_unavailable))
            }
            TextButton(onClick = onDelete, enabled = canMarkRead) { Text(stringResource(R.string.notifications_delete)) }
            if (notification.isUnread) {
                OutlinedButton(onClick = onMarkRead, enabled = canMarkRead) {
                    Text(stringResource(R.string.notifications_mark_read))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationCardPreview() {
    SportMateTheme { NotificationCard(notificationPreview(), true, {}, {}) }
}
