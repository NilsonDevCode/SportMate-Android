package com.sportmate.android.ui.activity.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.events.SportMateEventCard
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.RegistrationStatus
import com.sportmate.android.ui.activity.components.preview.activityPreviewRegistration
import com.sportmate.android.ui.activity.state.ActivityRegistrationRow

@Composable
internal fun ActivityRegistrationCard(
    row: ActivityRegistrationRow,
    sportName: String?,
    onEvent: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusRes = when (row.registration.status) {
        RegistrationStatus.CONFIRMED -> R.string.activity_registration_confirmed
        RegistrationStatus.CANCELLED -> R.string.activity_registration_cancelled
        RegistrationStatus.PENDING_RECONFIRMATION -> R.string.activity_registration_pending
    }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
        Text(stringResource(statusRes), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        val event = row.event
        if (event == null) {
            Text(stringResource(R.string.activity_event_unavailable))
            Text(row.registration.eventId, style = MaterialTheme.typography.bodySmall)
        } else {
            SportMateEventCard(event, sportName, onClick = { onEvent(event.id) })
            if (row.registration.status == RegistrationStatus.PENDING_RECONFIRMATION) {
                Text(stringResource(R.string.activity_reconfirm_hint), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ActivityRegistrationCardPreview() {
    SportMateTheme { ActivityRegistrationCard(activityPreviewRegistration(), null, {}) }
}
