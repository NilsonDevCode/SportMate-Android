package com.sportmate.android.ui.create.components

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
import com.sportmate.android.core.components.SportMatePrimaryButton
import com.sportmate.android.core.components.SportMateSecondaryButton
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.domain.model.MAINLAND_EVENT_ZONE
import com.sportmate.android.ui.create.CreateEventUiState
import com.sportmate.android.ui.eventform.EventForm
import com.sportmate.android.ui.eventform.components.EventFormFields
import com.sportmate.android.ui.eventform.components.SportMateDateTimeField
import com.sportmate.android.ui.session.messages.messageRes

@Composable
internal fun CreateEventContent(
    uiState: CreateEventUiState,
    onChange: (EventForm) -> Unit,
    onSelectLocation: (LocationBo) -> Unit,
    onSearchLocations: (Boolean) -> Unit,
    onRetrySports: () -> Unit,
    onSubmit: () -> Unit,
    onAcknowledge: () -> Unit,
    onStartAnother: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val submission = uiState.submission
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.screen_horizontal_padding)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_l)),
    ) {
        Text(stringResource(R.string.create_heading), style = MaterialTheme.typography.headlineLarge)
        val created = submission.createdEvent
        if (created != null) {
            Text(stringResource(R.string.create_success), style = MaterialTheme.typography.titleLarge)
            Text(created.title)
            SportMatePrimaryButton(stringResource(R.string.create_another), onStartAnother, modifier = Modifier.fillMaxWidth())
        } else if (submission.outcomeUncertain) {
            SportMateFormError(R.string.create_uncertain_outcome)
            Text(stringResource(R.string.create_uncertain_warning))
            SportMateSecondaryButton(stringResource(R.string.create_checked), onAcknowledge, modifier = Modifier.fillMaxWidth())
        } else if (submission.isSubmitting) {
            SportMateLoading(stringResource(R.string.create_publishing))
        } else {
            EventFormFields(uiState.form, onChange)
            CreateEventSportField(uiState, onChange, onRetrySports)
            CreateEventLocationField(uiState, onChange, onSearchLocations, onSelectLocation)
            SportMateDateTimeField(
                value = uiState.form.startsAt,
                onValueChange = { onChange(uiState.form.copy(startsAt = it)) },
                zoneId = uiState.form.location?.zoneId ?: MAINLAND_EVENT_ZONE,
                enabled = uiState.form.location != null,
            )
            SportMateDateTimeField(
                value = uiState.form.endsAt,
                onValueChange = { onChange(uiState.form.copy(endsAt = it)) },
                zoneId = uiState.form.location?.zoneId ?: MAINLAND_EVENT_ZONE,
                enabled = uiState.form.location != null,
                isEnd = true,
            )
            submission.validationError?.let { SportMateFormError(it) }
            submission.error?.let { SportMateFormError(it.messageRes()) }
            if (uiState.isRetryBlocked) Text(stringResource(R.string.create_retry_blocked))
            SportMatePrimaryButton(
                text = stringResource(R.string.create_publish),
                onClick = onSubmit,
                enabled = uiState.canSubmit,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CreateEventContentPreview() {
    SportMateTheme { CreateEventContent(CreateEventUiState(), {}, {}, {}, {}, {}, {}, {}) }
}
