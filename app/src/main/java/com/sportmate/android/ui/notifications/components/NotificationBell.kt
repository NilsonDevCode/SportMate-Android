package com.sportmate.android.ui.notifications.components

import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.sportmate.android.R

private const val NO_UNREAD = 0L
private const val MAX_VISIBLE_COUNT = 99L

@Composable
fun NotificationBell(unreadCount: Long?, onClick: () -> Unit) {
    val description = if (unreadCount == null) {
        stringResource(R.string.notifications_count_unknown)
    } else {
        stringResource(R.string.notifications_count, unreadCount)
    }
    IconButton(onClick = onClick) {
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
