package com.sportmate.android.ui.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateFormError
import com.sportmate.android.core.components.SportMateLoading
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.profile.ProfileUiState
import com.sportmate.android.ui.profile.state.ProfileAction
import com.sportmate.android.ui.session.messages.messageRes

@Composable
internal fun ProfileLocationResults(
    state: ProfileUiState,
    enabled: Boolean,
    onAction: (ProfileAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
        if (state.isSearchingLocations) SportMateLoading(text = stringResource(R.string.register_searching))
        state.locationError?.let { SportMateFormError(messageRes = it.messageRes()) }
        state.locations?.let { page ->
            if (page.results.isEmpty() && !state.isSearchingLocations) Text(stringResource(R.string.register_no_locations))
            page.results.forEach { location ->
                OutlinedButton(onClick = { onAction(ProfileAction.SelectLocation(location)) }, modifier = Modifier.fillMaxWidth(), enabled = enabled) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(location.localityName ?: location.municipalityName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            if (location.localityId == null) stringResource(R.string.profile_municipality_result, location.provinceName)
                            else stringResource(R.string.profile_locality_result, location.municipalityName, location.provinceName),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
            if (page.hasMore) {
                OutlinedButton(onClick = { onAction(ProfileAction.SearchLocations(true)) }, modifier = Modifier.fillMaxWidth(),
                    enabled = enabled && !state.isSearchingLocations && !state.isRetryBlocked) {
                    Text(stringResource(R.string.register_load_more))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileLocationResultsPreview() {
    SportMateTheme { ProfileLocationResults(ProfileUiState(), true, {}) }
}
