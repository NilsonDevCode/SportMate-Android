package com.sportmate.android.ui.activity.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.events.SportMateEventCard
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventStatus
import com.sportmate.android.ui.activity.components.preview.activityPreviewEvent

@Composable
internal fun ActivityOwnEventCard(
    event: EventBo,
    sportName: String?,
    showManagement: Boolean,
    onEvent: (String) -> Unit,
    onManage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
        SportMateEventCard(event, sportName, onClick = { onEvent(event.id) })
        if (event.status == EventStatus.CANCELLED) {
            Text(stringResource(R.string.activity_event_cancelled), color = MaterialTheme.colorScheme.error)
            event.cancellationReason?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
        if (showManagement) TextButton(onClick = { onManage(event.id) }) { Text(stringResource(R.string.activity_manage)) }
    }
}

@Preview(showBackground = true)
@Composable
private fun ActivityOwnEventCardPreview() {
    SportMateTheme { ActivityOwnEventCard(activityPreviewEvent(), null, true, {}, {}) }
}
