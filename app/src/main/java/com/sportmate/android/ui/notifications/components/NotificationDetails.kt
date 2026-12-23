package com.sportmate.android.ui.notifications.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.NotificationBo
import com.sportmate.android.domain.model.NotificationType
import com.sportmate.android.ui.notifications.components.preview.notificationPreview
import java.text.DateFormat
import java.util.Date
import kotlin.time.Instant

@Composable
internal fun NotificationDetails(notification: NotificationBo) {
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))) {
        Text(stringResource(R.string.notifications_device_zone))
        Text(stringResource(R.string.notifications_received_at, formatDate(notification.createdAt)))
        if (notification.reason.isNotBlank()) Text(stringResource(R.string.notifications_reason, notification.reason))
        if (notification.type == NotificationType.EVENT_CHANGED) {
            Text(stringResource(R.string.notifications_previous_start, formatDate(notification.previousStartsAt)))
            Text(stringResource(R.string.notifications_new_start, formatDate(notification.startsAt)))
            Text(stringResource(R.string.notifications_reconfirm_hint), style = MaterialTheme.typography.bodySmall)
        } else if (notification.type == NotificationType.EVENT_CANCELLED) {
            Text(stringResource(R.string.notifications_cancelled_start, formatDate(notification.startsAt)))
        }
    }
}

private fun formatDate(value: Instant): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        .format(Date(value.toEpochMilliseconds()))

@Preview(showBackground = true)
@Composable
private fun NotificationDetailsPreview() {
    SportMateTheme { NotificationDetails(notificationPreview()) }
}
