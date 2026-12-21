package com.sportmate.android.ui.notifications

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.notifications.components.NotificationsContent
import com.sportmate.android.ui.notifications.state.NotificationAction
import com.sportmate.android.ui.notifications.state.NotificationLoadState

@Composable
fun NotificationsScreen(
    state: NotificationsUiState,
    onAction: (NotificationAction) -> Unit,
    onEvent: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    NotificationsContent(state, onAction, onEvent, modifier)
}

@Preview(showBackground = true)
@Composable
private fun NotificationsScreenPreview() {
    SportMateTheme {
        NotificationsScreen(NotificationsUiState(loadState = NotificationLoadState.Empty), onAction = {}, onEvent = {})
    }
}
