package com.sportmate.android.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
import com.sportmate.android.ui.home.HomeUiState
import com.sportmate.android.ui.session.messages.messageRes

private const val TITLE_WEIGHT = 1f

@Composable
internal fun HomeContent(
    firstName: String,
    uiState: HomeUiState,
    onExplore: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onEvent: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val page = uiState.page
    val error = uiState.error
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(dimensionResource(R.dimen.screen_horizontal_padding)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_m)),
    ) {
        item { HomeHeader(firstName = firstName, onExplore = onExplore) }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.home_upcoming_events),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(TITLE_WEIGHT),
                )
                TextButton(
                    onClick = onRefresh,
                    enabled = !uiState.isLoading && !uiState.isLoadingMore && !uiState.isRetryBlocked,
                ) {
                    Text(stringResource(R.string.home_refresh))
                }
            }
        }
        when {
            uiState.isLoading -> item {
                SportMateLoading(text = stringResource(R.string.home_loading_events))
            }
            error != null -> item {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s))) {
                    SportMateFormError(messageRes = error.messageRes())
                    SportMateSecondaryButton(
                        text = stringResource(R.string.auth_retry),
                        onClick = onRefresh,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isRetryBlocked,
                    )
                }
            }
            page != null -> {
                if (page.events.isEmpty()) {
                    item { EventsEmptyContent() }
                } else {
                    items(page.events, key = { it.id }) { event ->
                        SportMateEventCard(event = event, sportName = uiState.sports[event.sportId]?.name, onClick = { onEvent(event.id) })
                    }
                }
                if (page.hasMore) {
                    item {
                        if (uiState.isLoadingMore) {
                            SportMateLoading(text = stringResource(R.string.home_loading_events))
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s))) {
                                uiState.loadMoreError?.let { SportMateFormError(messageRes = it.messageRes()) }
                                SportMateSecondaryButton(
                                    text = stringResource(
                                        if (uiState.loadMoreError != null) R.string.auth_retry else R.string.home_load_more,
                                    ),
                                    onClick = onLoadMore,
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = !uiState.isRetryBlocked,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentPreview() {
    SportMateTheme {
        HomeContent(
            firstName = stringResource(R.string.preview_first_name),
            uiState = HomeUiState(),
            onExplore = {},
            onRefresh = {},
            onLoadMore = {},
            onEvent = {},
        )
    }
}
