package com.sportmate.android.ui.profile.components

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
import com.sportmate.android.core.components.SportMateTextField
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.profile.ProfileUiState
import com.sportmate.android.ui.profile.state.ProfileAction

@Composable
internal fun ProfilePersonalEditor(
    state: ProfileUiState,
    enabled: Boolean,
    onAction: (ProfileAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val form = state.draft.form
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_m))) {
        Text(stringResource(R.string.profile_edit_personal), style = MaterialTheme.typography.headlineSmall)
        SportMateTextField(form.firstName, stringResource(R.string.register_first_name), { onAction(ProfileAction.FirstNameChanged(it)) }, enabled = enabled)
        SportMateTextField(form.lastName, stringResource(R.string.register_last_name), { onAction(ProfileAction.LastNameChanged(it)) }, enabled = enabled)
        state.citizen?.let { citizen ->
            Text(stringResource(R.string.profile_read_only_email, citizen.email), style = MaterialTheme.typography.bodyMedium)
        }
        ProfileResidenceContent(state.citizen, state.residence)
        ProfileLocationPicker(state, enabled, onAction)
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfilePersonalEditorPreview() {
    SportMateTheme { ProfilePersonalEditor(ProfileUiState(), true, {}) }
}
