package com.sportmate.android.ui.activity.history

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.EventHistoryMutation
import com.sportmate.android.domain.model.EventHistoryScope

@Composable
internal fun EventHistoryConfirmation(action: EventHistoryMutation, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.history_delete_title)) },
        text = { Text(when (action) {
            is EventHistoryMutation.Delete -> stringResource(R.string.history_delete_one_message)
            is EventHistoryMutation.DeleteMultiple -> stringResource(R.string.history_delete_multiple_message, action.eventIds.size)
            is EventHistoryMutation.Clear -> stringResource(R.string.history_clear_message, stringResource(historyScopeRes(action.scope)))
        }) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.history_delete)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.date_cancel)) } },
    )
}

@Preview(showBackground = true)
@Composable
private fun EventHistoryConfirmationPreview() {
    SportMateTheme { EventHistoryConfirmation(EventHistoryMutation.Clear(EventHistoryScope.ALL), {}, {}) }
}
