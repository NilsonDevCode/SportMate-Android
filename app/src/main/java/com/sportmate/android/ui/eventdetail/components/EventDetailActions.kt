package com.sportmate.android.ui.eventdetail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMatePrimaryButton
import com.sportmate.android.core.components.SportMateSecondaryButton
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.eventdetail.EventDetailUiState

@Composable
internal fun EventDetailActions(
    state: EventDetailUiState,
    onRegister: () -> Unit,
    onCancel: () -> Unit,
    onReconfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s))) {
        state.registration?.let { Text(stringResource(it.status.labelRes())) }
        if (state.isOrganizer) Text(stringResource(R.string.detail_organizer))
        if (state.canRegister) SportMatePrimaryButton(
            text = stringResource(R.string.detail_register), onClick = onRegister, modifier = Modifier.fillMaxWidth(),
        )
        if (state.canReconfirm) SportMatePrimaryButton(
            text = stringResource(R.string.detail_reconfirm), onClick = onReconfirm, modifier = Modifier.fillMaxWidth(),
        )
        if (state.canCancel) SportMateSecondaryButton(
            text = stringResource(R.string.detail_cancel), onClick = onCancel, modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EventDetailActionsPreview() {
    SportMateTheme { EventDetailActions(EventDetailUiState(), {}, {}, {}) }
}
