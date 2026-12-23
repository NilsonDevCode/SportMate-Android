package com.sportmate.android.ui.eventdetail.participant.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateFormError
import com.sportmate.android.core.components.SportMateLoading
import com.sportmate.android.ui.eventdetail.participant.ParticipantUiState
import com.sportmate.android.ui.session.messages.messageRes

private const val FIRST_PAGE = 0
private const val PAGE_STEP = 1

@Composable
internal fun ParticipantContent(
    state: ParticipantUiState,
    onRefresh: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onExpel: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val enabled = !state.isLoading && !state.isExpelling
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s))) {
        Text(stringResource(R.string.participant_title), style = MaterialTheme.typography.titleLarge)
        state.error?.let { SportMateFormError(it.messageRes()) }
        state.mutationError?.let { SportMateFormError(it.messageRes()) }
        if (!enabled) SportMateLoading(stringResource(R.string.detail_loading))
        if (enabled && state.error == null && state.items.isEmpty()) Text(stringResource(R.string.participant_empty))
        state.items.forEach { participant ->
            ParticipantRow(participant, enabled && !state.needsEventRefresh && state.error == null) { onExpel(participant.registrationId) }
            HorizontalDivider()
        }
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
            TextButton(onClick = onPrevious, enabled = enabled && state.page > FIRST_PAGE) { Text(stringResource(R.string.participant_previous)) }
            TextButton(onClick = onNext, enabled = enabled && state.page + PAGE_STEP < state.totalPages) { Text(stringResource(R.string.participant_next)) }
            TextButton(onClick = onRefresh, enabled = enabled) { Text(stringResource(R.string.home_refresh)) }
        }
    }
    state.pendingExpulsion?.let { ParticipantExpulsionDialog(it, onDismiss, onConfirm) }
}
