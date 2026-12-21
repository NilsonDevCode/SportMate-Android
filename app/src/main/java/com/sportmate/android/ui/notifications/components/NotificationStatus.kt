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
import com.sportmate.android.core.components.SportMateFormError
import com.sportmate.android.core.components.SportMateLoading
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.notifications.NotificationsUiState
import com.sportmate.android.ui.notifications.state.NotificationAction
import com.sportmate.android.ui.notifications.state.NotificationLoadState
import com.sportmate.android.ui.session.messages.messageRes

@Composable
internal fun NotificationStatus(state: NotificationsUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
        val operation = state.operation
        if (operation != null || state.loadState == NotificationLoadState.Loading) {
            val message = when (operation) {
                NotificationAction.MarkAllRead -> R.string.notifications_marking_all
                is NotificationAction.MarkRead -> R.string.notifications_marking
                else -> R.string.notifications_loading
            }
            SportMateLoading(text = stringResource(message))
        }
        if (operation == null) {
            state.error?.let { SportMateFormError(messageRes = it.messageRes()) }
            if (state.requiresRefresh) Text(stringResource(R.string.notifications_refresh_required))
            if (state.isRetryBlocked) Text(stringResource(R.string.auth_wait_retry))
        }
        if (state.loadState == NotificationLoadState.Empty && operation == null) {
            Text(stringResource(R.string.notifications_empty), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationStatusPreview() {
    SportMateTheme { NotificationStatus(NotificationsUiState(loadState = NotificationLoadState.Empty)) }
}
