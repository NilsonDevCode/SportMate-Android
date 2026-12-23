package com.sportmate.android.ui.eventdetail.participant.components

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
import com.sportmate.android.R
import com.sportmate.android.domain.model.ParticipantDetailsBo
import com.sportmate.android.domain.model.RegistrationStatus

@Composable
internal fun ParticipantRow(participant: ParticipantDetailsBo, enabled: Boolean, onExpel: () -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
        Text(stringResource(R.string.participant_name, participant.firstName, participant.lastName), style = MaterialTheme.typography.titleMedium)
        participant.municipalityName?.let { Text(stringResource(R.string.participant_municipality, it)) }
        participant.localityName?.let { Text(stringResource(R.string.participant_locality, it)) }
        Text(stringResource(when (participant.status) {
            RegistrationStatus.CONFIRMED -> R.string.participant_confirmed
            RegistrationStatus.PENDING_RECONFIRMATION -> R.string.participant_pending
            RegistrationStatus.CANCELLED -> R.string.participant_cancelled
        }))
        if (participant.canExpel) TextButton(onClick = onExpel, enabled = enabled) {
            Text(stringResource(R.string.participant_expel), color = MaterialTheme.colorScheme.error)
        }
    }
}
