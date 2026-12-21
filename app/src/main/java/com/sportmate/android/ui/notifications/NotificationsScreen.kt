package com.sportmate.android.ui.notifications

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.navigation.components.PendingDestinationContent

@Composable
fun NotificationsScreen(modifier: Modifier = Modifier) {
    PendingDestinationContent(modifier = modifier)
}

@Preview(showBackground = true)
@Composable
private fun NotificationsScreenPreview() {
    SportMateTheme { NotificationsScreen() }
}
