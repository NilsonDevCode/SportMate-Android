package com.sportmate.android.ui.explore.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateFormError
import com.sportmate.android.core.components.SportMateLoading
import com.sportmate.android.core.components.SportMateSecondaryButton
import com.sportmate.android.core.components.events.EventsEmptyContent
import com.sportmate.android.core.components.events.SportMateEventCard
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.domain.model.EventStatus
import com.sportmate.android.ui.explore.ExploreUiState
import com.sportmate.android.ui.explore.filter.ExploreFilters
import com.sportmate.android.ui.session.messages.messageRes

@Composable
internal fun ExploreContent(
    uiState: ExploreUiState,
    onChange: (ExploreFilters) -> Unit,
    onSearchLocation: (Boolean) -> Unit,
    onSelectLocation: (LocationBo) -> Unit,
    onApply: () -> Unit,
    onClear: () -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onEvent: (String) -> Unit,
    onStatus: (EventStatus) -> Unit,
    modifier: Modifier = Modifier,
) {
    val page = uiState.page
    val error = uiState.error
    val sports = uiState.sports.associateBy { it.id }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(dimensionResource(R.dimen.screen_horizontal_padding)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_m)),
    ) {
        item { ExploreStatusTabs(uiState.status, !uiState.isRetryBlocked, onStatus) }
        item { ExploreFilterContent(uiState, onChange, onSearchLocation, onSelectLocation, onApply, onClear) }
        if (!uiState.isLoading && !uiState.isLoadingMore && error == null) item {
            SportMateSecondaryButton(
                text = stringResource(R.string.home_refresh), onClick = onRetry,
                enabled = !uiState.isRetryBlocked, modifier = Modifier.fillMaxWidth(),
            )
        }
        when {
            uiState.isLoading -> item { SportMateLoading(text = stringResource(R.string.home_loading_events)) }
            error != null -> item {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s))) {
                    SportMateFormError(error.messageRes())
                    SportMateSecondaryButton(text = stringResource(R.string.auth_retry), onClick = onRetry, enabled = !uiState.isRetryBlocked, modifier = Modifier.fillMaxWidth())
                }
            }
            page != null -> {
                if (page.events.isEmpty()) item { EventsEmptyContent() }
                items(page.events, key = { it.id }) { event ->
                    SportMateEventCard(event, sports[event.sportId]?.name, onClick = { onEvent(event.id) })
                }
                if (page.hasMore) item {
                    if (uiState.isLoadingMore) SportMateLoading(text = stringResource(R.string.home_loading_events))
                    else Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s))) {
                        uiState.loadMoreError?.let { SportMateFormError(it.messageRes()) }
                        SportMateSecondaryButton(
                            text = stringResource(if (uiState.loadMoreError == null) R.string.home_load_more else R.string.auth_retry),
                            onClick = onLoadMore, enabled = !uiState.isRetryBlocked, modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ExploreContentPreview() {
    SportMateTheme { ExploreContent(ExploreUiState(), {}, {}, {}, {}, {}, {}, {}, {}, {}) }
}
