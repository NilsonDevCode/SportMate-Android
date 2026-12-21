package com.sportmate.android.ui.notifications.components

import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme

private const val NO_UNREAD = 0L
private const val MAX_VISIBLE_COUNT = 99L

@Composable
fun NotificationBell(unreadCount: Long?, onClick: () -> Unit, enabled: Boolean = true) {
    val description = if (unreadCount == null) {
        stringResource(R.string.notifications_count_unknown)
    } else {
        stringResource(R.string.notifications_count, unreadCount)
    }
    IconButton(onClick = onClick, enabled = enabled) {
        BadgedBox(badge = {
            if (unreadCount != null && unreadCount > NO_UNREAD) {
                Badge {
                    Text(if (unreadCount > MAX_VISIBLE_COUNT) stringResource(R.string.notifications_count_overflow) else unreadCount.toString())
                }
            }
        }) {
            Icon(painterResource(R.drawable.ic_nav_notifications), description)
        }
    }
}

private const val PREVIEW_UNREAD_COUNT = 3L

@Preview(showBackground = true)
@Composable
private fun NotificationBellPreview() {
    SportMateTheme { NotificationBell(PREVIEW_UNREAD_COUNT, {}) }
}
