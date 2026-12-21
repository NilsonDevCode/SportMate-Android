package com.sportmate.android.ui.register.components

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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateFormError
import com.sportmate.android.core.components.SportMateLoading
import com.sportmate.android.core.components.SportMateTextField
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.ui.register.LocationSearchState
import com.sportmate.android.ui.register.form.RegisterForm

@Composable
fun RegisterLocation(
    form: RegisterForm,
    search: LocationSearchState,
    onQueryChange: (String) -> Unit,
    onSelect: (LocationBo) -> Unit,
    onPostalChange: (String) -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s)),
    ) {
        Text(text = stringResource(R.string.register_residence), style = MaterialTheme.typography.titleLarge)
        SportMateTextField(
            value = form.locationQuery, label = stringResource(R.string.register_location_search),
            onValueChange = onQueryChange, enabled = enabled,
        )
        val selected = form.selectedLocation
        if (selected != null) {
            Text(
                text = stringResource(R.string.register_selected_location, selected.localityName ?: selected.municipalityName),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.register_location_detail, selected.municipalityName, selected.provinceName),
                style = MaterialTheme.typography.bodyMedium,
            )
            if (selected.postalCodes.isNotEmpty()) {
                SportMateTextField(
                    value = form.postalCode, label = stringResource(R.string.register_postal_optional),
                    onValueChange = onPostalChange, enabled = enabled, keyboardType = KeyboardType.Number,
                )
                Text(text = stringResource(R.string.register_postal_help), style = MaterialTheme.typography.bodySmall)
            }
        } else {
            when (search) {
                LocationSearchState.Idle -> Text(text = stringResource(R.string.register_location_hint))
                LocationSearchState.Loading -> SportMateLoading(text = stringResource(R.string.register_searching))
                is LocationSearchState.Error -> {
                    SportMateFormError(messageRes = search.messageRes)
                    TextButton(onClick = onRetry, enabled = enabled) { Text(text = stringResource(R.string.auth_retry)) }
                }
                is LocationSearchState.Results -> {
                    if (search.value.results.isEmpty()) Text(text = stringResource(R.string.register_no_locations))
                    search.value.results.forEach { location ->
                        LocationResultItem(location = location, onClick = { onSelect(location) }, enabled = enabled)
                    }
                    if (search.isLoadingMore) {
                        SportMateLoading(text = stringResource(R.string.register_searching))
                    } else if (search.value.hasMore) {
                        search.loadMoreErrorRes?.let { SportMateFormError(messageRes = it) }
                        TextButton(onClick = onLoadMore, enabled = enabled) {
                            Text(text = stringResource(R.string.register_load_more))
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterLocationPreview() {
    SportMateTheme {
        RegisterLocation(
            form = RegisterForm(), search = LocationSearchState.Idle,
            onQueryChange = {}, onSelect = {}, onPostalChange = {}, onRetry = {}, onLoadMore = {},
        )
    }
}
