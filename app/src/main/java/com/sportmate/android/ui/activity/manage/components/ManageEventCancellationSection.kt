package com.sportmate.android.ui.activity.manage.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme

@Composable
internal fun ManageEventCancellationSection(
    reason: String,
    showConfirmation: Boolean,
    enabled: Boolean,
    onReason: (String) -> Unit,
    onRequest: () -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s))) {
        Text(stringResource(R.string.manage_cancel_heading), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.error)
        OutlinedTextField(value = reason, onValueChange = onReason, label = { Text(stringResource(R.string.manage_cancel_reason)) },
            modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium)
        TextButton(onClick = onRequest, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.manage_cancel_event), color = if (enabled) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    if (showConfirmation) AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.manage_cancel_heading)) },
        text = { Text(stringResource(R.string.manage_cancel_warning)) },
        confirmButton = { TextButton(onClick = onConfirm, enabled = enabled) { Text(stringResource(R.string.manage_cancel_event), color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.date_cancel)) } },
    )
}

@Preview(showBackground = true)
@Composable
private fun ManageEventCancellationSectionPreview() {
    SportMateTheme { ManageEventCancellationSection(stringResource(R.string.manage_cancel_warning), false, true, {}, {}, {}, {}) }
}
