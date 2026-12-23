package com.sportmate.android.ui.explore

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.explore.components.ExploreContent

@Composable
fun ExploreScreen(
    onEvent: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExploreViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onRetry() }
    ExploreContent(
        uiState = uiState,
        onChange = viewModel::onFiltersChanged,
        onSearchLocation = viewModel::onSearchLocations,
        onSelectLocation = viewModel::onLocationSelected,
        onApply = viewModel::onApply,
        onClear = viewModel::onClear,
        onRetry = viewModel::onRetry,
        onLoadMore = viewModel::onLoadMore,
        onEvent = onEvent,
        onStatus = viewModel::onStatusChanged,
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun ExploreScreenPreview() {
    SportMateTheme { ExploreContent(ExploreUiState(), {}, {}, {}, {}, {}, {}, {}, {}, {}) }
}
