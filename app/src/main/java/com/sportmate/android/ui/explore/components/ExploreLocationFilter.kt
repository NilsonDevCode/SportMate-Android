package com.sportmate.android.ui.explore.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateFormError
import com.sportmate.android.core.components.SportMateTextField
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.ui.explore.ExploreUiState
import com.sportmate.android.ui.session.messages.messageRes

private const val MIN_QUERY_LENGTH = 2

@Composable
internal fun ExploreLocationFilter(
    uiState: ExploreUiState,
    onQueryChange: (String) -> Unit,
    onSearch: (Boolean) -> Unit,
    onSelect: (LocationBo) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
        SportMateTextField(uiState.filters.locationQuery, stringResource(R.string.explore_location), onQueryChange)
        TextButton(onClick = { onSearch(false) }, enabled = !uiState.isSearchingLocations && !uiState.isRetryBlocked && uiState.filters.locationQuery.trim().length >= MIN_QUERY_LENGTH) {
            Text(stringResource(R.string.explore_find_location))
        }
        if (uiState.isSearchingLocations) Text(stringResource(R.string.home_loading_events))
        uiState.locationError?.let { SportMateFormError(it.messageRes()) }
        uiState.locations?.let { results ->
            if (results.results.isEmpty()) Text(stringResource(R.string.explore_no_locations))
            results.results.forEach { location ->
                TextButton(onClick = { onSelect(location) }) {
                    Text(stringResource(R.string.explore_location_label, location.localityName ?: location.municipalityName, location.municipalityName, location.provinceName))
                }
            }
            if (results.hasMore) TextButton(onClick = { onSearch(true) }, enabled = !uiState.isSearchingLocations && !uiState.isRetryBlocked) {
                Text(stringResource(R.string.home_load_more))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ExploreLocationFilterPreview() {
    SportMateTheme { ExploreLocationFilter(ExploreUiState(), {}, {}, {}) }
}
