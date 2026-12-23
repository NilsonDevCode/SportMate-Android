package com.sportmate.android.ui.eventdetail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateFormError
import com.sportmate.android.core.components.SportMateLoading
import com.sportmate.android.core.components.SportMateSecondaryButton
import com.sportmate.android.core.components.events.SportMateEventCard
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.eventdetail.EventDetailUiState
import com.sportmate.android.ui.session.messages.messageRes

@Composable
internal fun EventDetailContent(
    state: EventDetailUiState,
    onRetry: () -> Unit,
    onRegister: () -> Unit,
    onCancel: () -> Unit,
    onReconfirm: () -> Unit,
    onMaps: (String) -> Unit,
    modifier: Modifier = Modifier,
    participants: @Composable (String) -> Unit = {},
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.screen_horizontal_padding)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_m)),
    ) {
        state.completedAction?.let {
            Text(stringResource(it.successRes()), color = MaterialTheme.colorScheme.primary)
        }
        state.actionError?.let { SportMateFormError(it.messageRes()) }
        state.error?.let { SportMateFormError(it.messageRes()) }
        if (state.isWorking) SportMateLoading(stringResource(R.string.detail_loading))
        state.event?.let { event ->
            SportMateEventCard(event, state.sportName)
            Text(stringResource(R.string.detail_description), style = MaterialTheme.typography.titleLarge)
            Text(event.description, style = MaterialTheme.typography.bodyLarge)
            SportMateSecondaryButton(
                text = stringResource(R.string.detail_maps),
                onClick = { onMaps(event.mapsUrl) },
                modifier = Modifier.fillMaxWidth(),
            )
            EventDetailActions(state, onRegister, onCancel, onReconfirm)
            if (state.isOrganizer) participants(event.id)
        }
        if (!state.isWorking) {
            SportMateSecondaryButton(
                text = stringResource(if (state.error != null) R.string.auth_retry else R.string.home_refresh),
                onClick = onRetry,
                enabled = !state.isRetryBlocked,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (state.isRetryBlocked) Text(stringResource(R.string.detail_retry_blocked))
    }
}

@Preview(showBackground = true)
@Composable
private fun EventDetailContentPreview() {
    SportMateTheme { EventDetailContent(EventDetailUiState(), {}, {}, {}, {}, {}) }
}
