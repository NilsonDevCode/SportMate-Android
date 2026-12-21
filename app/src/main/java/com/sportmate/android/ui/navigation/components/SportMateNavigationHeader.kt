package com.sportmate.android.ui.navigation.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.navigation.Destination
import com.sportmate.android.ui.notifications.components.NotificationBell

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SportMateNavigationHeader(
    destination: Destination,
    onNotifications: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    unreadCount: Long? = null,
    enabled: Boolean = true,
) {
    val managing = destination is Destination.ManageEvent
    val detail = destination is Destination.EventDetail || managing
    val notifications = destination == Destination.Notifications
    val title = if (managing) R.string.activity_manage else if (detail) R.string.detail_title else SportMateTab.entries.firstOrNull { it.destination == destination }
        ?.labelRes ?: R.string.nav_notifications
    TopAppBar(
        modifier = modifier,
        title = { Text(stringResource(title)) },
        navigationIcon = {
            if (notifications || detail) {
                IconButton(onClick = onBack, enabled = enabled) {
                    Icon(painterResource(R.drawable.ic_nav_back), stringResource(R.string.nav_back))
                }
            }
        },
        actions = {
            if (!notifications && !detail) {
                NotificationBell(unreadCount = unreadCount, onClick = onNotifications, enabled = enabled)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun SportMateNavigationHeaderPreview() {
    SportMateTheme {
        SportMateNavigationHeader(Destination.Home, onNotifications = {}, onBack = {})
    }
}
