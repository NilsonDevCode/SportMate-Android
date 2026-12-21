package com.sportmate.android.ui.explore.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateDateField
import com.sportmate.android.core.components.SportMateFormError
import com.sportmate.android.core.components.SportMatePrimaryButton
import com.sportmate.android.core.components.SportMateTextField
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.EventOrganizerType
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.ui.explore.ExploreUiState
import com.sportmate.android.ui.explore.filter.ExploreFilters

@Composable
internal fun ExploreFilterContent(
    uiState: ExploreUiState,
    onChange: (ExploreFilters) -> Unit,
    onSearchLocation: (Boolean) -> Unit,
    onSelectLocation: (LocationBo) -> Unit,
    onApply: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val filters = uiState.filters
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s))) {
        SportMateTextField(filters.text, stringResource(R.string.explore_text), { onChange(filters.copy(text = it)) })
        TextButton(onClick = { expanded = !expanded }) {
            Text(stringResource(if (expanded) R.string.explore_hide_filters else R.string.explore_show_filters))
        }
        if (expanded) {
            val categories = uiState.sports.associate { it.category to it.categoryName }
            val municipal = stringResource(R.string.event_municipal)
            val privateEvent = stringResource(R.string.event_private)
            ExploreChoice(
                label = stringResource(R.string.explore_category), selected = filters.category,
                options = categories.keys.toList(), optionLabel = { categories[it].orEmpty() },
                onSelect = { onChange(filters.copy(category = it, sportId = null)) },
            )
            val sports = uiState.sports.filter { filters.category == null || it.category == filters.category }
            ExploreChoice(
                label = stringResource(R.string.explore_sport), selected = sports.firstOrNull { it.id == filters.sportId },
                options = sports, optionLabel = { it.name }, onSelect = { onChange(filters.copy(sportId = it?.id)) },
            )
            ExploreChoice(
                label = stringResource(R.string.explore_organizer), selected = filters.organizer,
                options = EventOrganizerType.entries, optionLabel = { if (it == EventOrganizerType.MUNICIPAL) municipal else privateEvent },
                onSelect = { onChange(filters.copy(organizer = it)) },
            )
            ExploreLocationFilter(uiState, { onChange(filters.copy(locationQuery = it)) }, onSearchLocation, onSelectLocation)
            SportMateTextField(filters.postalCode, stringResource(R.string.explore_postal), { onChange(filters.copy(postalCode = it)) }, keyboardType = KeyboardType.Number)
            SportMateDateField(
                value = filters.from,
                label = stringResource(R.string.explore_from),
                onValueChange = { onChange(filters.copy(from = it)) },
            )
            SportMateDateField(
                value = filters.to,
                label = stringResource(R.string.explore_to),
                onValueChange = { onChange(filters.copy(to = it)) },
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = filters.availableOnly, onCheckedChange = { onChange(filters.copy(availableOnly = it)) })
                Text(stringResource(R.string.explore_available))
            }
        }
        uiState.validationError?.let { SportMateFormError(it) }
        SportMatePrimaryButton(text = stringResource(R.string.explore_apply), onClick = { onApply() }, enabled = !uiState.isRetryBlocked, modifier = Modifier.fillMaxWidth())
        TextButton(onClick = onClear, enabled = !uiState.isRetryBlocked) { Text(stringResource(R.string.explore_clear)) }
    }
}

@Preview(showBackground = true)
@Composable
private fun ExploreFilterContentPreview() {
    SportMateTheme { ExploreFilterContent(ExploreUiState(), {}, {}, {}, {}, {}) }
}
