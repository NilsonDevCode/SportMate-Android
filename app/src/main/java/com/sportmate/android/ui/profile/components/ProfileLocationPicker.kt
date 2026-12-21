package com.sportmate.android.ui.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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

private const val MIN_QUERY_LENGTH = 2
private const val EMPTY_TEXT = ""

@Composable
internal fun ProfileLocationPicker(
    state: ProfileUiState,
    enabled: Boolean,
    onAction: (ProfileAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val form = state.draft.form
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s))) {
        Text(stringResource(R.string.profile_change_residence), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.profile_residence_help), style = MaterialTheme.typography.bodySmall)
        SportMateTextField(form.locationQuery, stringResource(R.string.register_location_search), { onAction(ProfileAction.LocationQueryChanged(it)) }, enabled = enabled)
        OutlinedButton(
            onClick = { onAction(ProfileAction.SearchLocations()) }, modifier = Modifier.fillMaxWidth(),
            enabled = enabled && !state.isSearchingLocations && !state.isRetryBlocked && form.locationQuery.trim().length >= MIN_QUERY_LENGTH,
        ) { Text(stringResource(R.string.profile_search_locations)) }
        ProfileLocationResults(state, enabled, onAction)
        form.location?.let { location ->
            Text(stringResource(R.string.register_selected_location, location.localityName ?: location.municipalityName), style = MaterialTheme.typography.titleSmall)
            ProfilePostalSelector(location.postalCodes, form.postalCode, enabled, onAction)
        }
        if (form.locationQuery.isNotEmpty() || form.location != null) {
            TextButton(onClick = { onAction(ProfileAction.LocationQueryChanged(EMPTY_TEXT)) }, enabled = enabled) {
                Text(stringResource(R.string.profile_keep_residence))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileLocationPickerPreview() {
    SportMateTheme { ProfileLocationPicker(ProfileUiState(), true, {}) }
}
