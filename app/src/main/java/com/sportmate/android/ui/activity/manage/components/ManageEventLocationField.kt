package com.sportmate.android.ui.activity.manage.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateFormError
import com.sportmate.android.core.components.SportMateLoading
import com.sportmate.android.core.components.SportMateTextField
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.ui.activity.manage.ManageEventUiState
import com.sportmate.android.ui.create.form.CreateEventForm
import com.sportmate.android.ui.session.messages.messageRes

private const val MIN_QUERY_LENGTH = 2
private const val EMPTY_TEXT = ""

@Composable
internal fun ManageEventLocationField(
    state: ManageEventUiState,
    onChange: (CreateEventForm) -> Unit,
    onSearch: (Boolean) -> Unit,
    onSelect: (LocationBo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val form = state.draft.fields
    val canSearch = !state.isSearchingLocations && !state.isRetryBlocked
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
        state.event?.let { event ->
            Text(stringResource(R.string.manage_original_location, event.location.localityName, event.location.municipalityName),
                style = MaterialTheme.typography.bodyMedium)
        }
        SportMateTextField(form.locationQuery, stringResource(R.string.manage_new_location), { onChange(form.copy(locationQuery = it)) })
        Text(stringResource(R.string.manage_location_hint), style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = { onSearch(false) }, enabled = canSearch && form.locationQuery.trim().length >= MIN_QUERY_LENGTH) {
            Text(stringResource(R.string.explore_find_location))
        }
        form.location?.let { location ->
            Text(stringResource(R.string.explore_location_label, location.localityName ?: location.municipalityName, location.municipalityName, location.provinceName))
        }
        if (form.locationQuery.isNotEmpty()) TextButton(onClick = { onChange(form.copy(locationQuery = EMPTY_TEXT, location = null)) }) {
            Text(stringResource(R.string.manage_keep_location))
        }
        if (state.isSearchingLocations) SportMateLoading(stringResource(R.string.create_loading_locations))
        state.locationError?.let { SportMateFormError(it.messageRes()) }
        state.locations?.let { page ->
            val localities = page.results.filter { it.localityId != null }
            if (localities.isEmpty()) Text(stringResource(R.string.create_no_localities))
            localities.forEach { location ->
                TextButton(onClick = { onSelect(location) }) {
                    Text(stringResource(R.string.explore_location_label, location.localityName ?: location.municipalityName, location.municipalityName, location.provinceName))
                }
            }
            if (page.hasMore) TextButton(onClick = { onSearch(true) }, enabled = canSearch) { Text(stringResource(R.string.home_load_more)) }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ManageEventLocationFieldPreview() {
    SportMateTheme { ManageEventLocationField(ManageEventUiState(), {}, {}, {}) }
}
