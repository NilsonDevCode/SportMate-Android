package com.sportmate.android.ui.create.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateFormError
import com.sportmate.android.core.components.SportMateLoading
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.create.CreateEventUiState
import com.sportmate.android.ui.eventform.EventForm
import com.sportmate.android.ui.eventform.components.EventSportDialog
import com.sportmate.android.ui.session.messages.messageRes

@Composable
internal fun CreateEventSportField(
    uiState: CreateEventUiState,
    onChange: (EventForm) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
        OutlinedButton(onClick = { showPicker = true }, enabled = uiState.sports.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
            Text(uiState.form.sport?.name ?: stringResource(R.string.create_choose_sport))
        }
        if (uiState.isLoadingSports) SportMateLoading(stringResource(R.string.create_loading_sports))
        uiState.sportsError?.let {
            SportMateFormError(it.messageRes())
            TextButton(onClick = onRetry, enabled = !uiState.isRetryBlocked) { Text(stringResource(R.string.auth_retry)) }
        }
    }
    if (showPicker) {
        EventSportDialog(
            sports = uiState.sports,
            onSelect = { sport -> onChange(uiState.form.copy(sport = sport)); showPicker = false },
            onDismiss = { showPicker = false },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CreateEventSportFieldPreview() {
    SportMateTheme { CreateEventSportField(CreateEventUiState(), {}, {}) }
}
