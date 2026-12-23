package com.sportmate.android.ui.activity.history

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.events.SportMateEventCard
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventHistoryMutation
import com.sportmate.android.ui.activity.components.preview.activityPreviewEvent

@Composable
internal fun EventHistoryRow(event: EventBo, selected: Boolean, enabled: Boolean, onEvent: (String) -> Unit,
    onToggle: (String) -> Unit, onRequest: (EventHistoryMutation) -> Unit) {
    Column {
        SportMateEventCard(event, null, onClick = { onEvent(event.id) })
        Row {
            Checkbox(checked = selected, onCheckedChange = { onToggle(event.id) }, enabled = enabled)
            TextButton(onClick = { onToggle(event.id) }, enabled = enabled) { Text(stringResource(R.string.history_select)) }
            TextButton(onClick = { onRequest(EventHistoryMutation.Delete(event.id)) }, enabled = enabled) { Text(stringResource(R.string.history_delete)) }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EventHistoryRowPreview() {
    SportMateTheme { EventHistoryRow(activityPreviewEvent(), false, true, {}, {}, {}) }
}
