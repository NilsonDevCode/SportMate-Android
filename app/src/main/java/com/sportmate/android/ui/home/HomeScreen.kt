package com.sportmate.android.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.ui.home.components.HomeContent

@Composable
fun HomeScreen(
    citizen: CitizenBo,
    onExplore: () -> Unit,
    onEvent: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(citizen) {
        viewModel.onCitizenChanged(citizen)
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onRefresh() }
    HomeContent(
        firstName = citizen.firstName,
        uiState = uiState,
        onExplore = onExplore,
        onRefresh = viewModel::onRefresh,
        onLoadMore = viewModel::onLoadMore,
        onEvent = onEvent,
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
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
