package com.sportmate.android.ui.activity.manage.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateFormError
import com.sportmate.android.core.components.SportMatePrimaryButton
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.domain.model.MAINLAND_EVENT_ZONE
import com.sportmate.android.ui.activity.manage.ManageEventUiState
import com.sportmate.android.ui.eventform.EventForm
import com.sportmate.android.ui.eventform.components.EventFormFields
import com.sportmate.android.ui.eventform.components.SportMateDateTimeField
import com.sportmate.android.ui.session.messages.messageRes

@Composable
internal fun ManageEventFormContent(
    state: ManageEventUiState,
    onFields: (EventForm) -> Unit,
    onChangeReason: (String) -> Unit,
    onCancellationReason: (String) -> Unit,
    onSearch: (Boolean) -> Unit,
    onSelect: (LocationBo) -> Unit,
    onSave: () -> Unit,
    onRequestCancellation: () -> Unit,
    onDismissCancellation: () -> Unit,
    onConfirmCancellation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fields = state.draft.fields
    val event = state.event
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_m))) {
        event?.let { Text(stringResource(R.string.manage_current_capacity, it.occupiedPlaces, it.capacity), style = MaterialTheme.typography.bodyMedium) }
        EventFormFields(fields, onFields)
        ManageEventSportField(fields.sport ?: state.sports.firstOrNull { it.id == event?.sportId }, state.sports,
            { onFields(fields.copy(sport = it)) })
        ManageEventLocationField(state, onFields, onSearch, onSelect)
        SportMateDateTimeField(
            value = fields.startsAt,
            onValueChange = { onFields(fields.copy(startsAt = it)) },
            zoneId = fields.location?.zoneId ?: event?.location?.zoneId ?: MAINLAND_EVENT_ZONE,
            enabled = event != null && (fields.location != null || fields.locationQuery.isBlank()),
        )
        SportMateDateTimeField(
            value = fields.endsAt,
            onValueChange = { onFields(fields.copy(endsAt = it)) },
            zoneId = fields.location?.zoneId ?: event?.location?.zoneId ?: MAINLAND_EVENT_ZONE,
            enabled = event != null && (fields.location != null || fields.locationQuery.isBlank()),
            isEnd = true,
        )
        OutlinedTextField(value = state.draft.changeReason, onValueChange = onChangeReason,
            label = { Text(stringResource(R.string.manage_change_reason)) }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium)
        Text(stringResource(R.string.manage_change_hint), style = MaterialTheme.typography.bodySmall)
        state.submission.error?.let { SportMateFormError(it.messageRes()) }
        state.submission.validationError?.let { SportMateFormError(it) }
        SportMatePrimaryButton(stringResource(R.string.manage_save), onSave,
            enabled = !state.isRetryBlocked, modifier = Modifier.fillMaxWidth())
        HorizontalDivider()
        ManageEventCancellationSection(state.draft.cancellationReason, state.submission.confirmCancellation, !state.isRetryBlocked,
            onCancellationReason, onRequestCancellation, onDismissCancellation, onConfirmCancellation)
    }
}

@Preview(showBackground = true)
@Composable
private fun ManageEventFormContentPreview() {
    SportMateTheme { ManageEventFormContent(ManageEventUiState(), {}, {}, {}, {}, {}, {}, {}, {}, {}) }
}
