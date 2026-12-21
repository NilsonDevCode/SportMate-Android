package com.sportmate.android.ui.activity

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.activity.components.ActivityContent

@Composable
fun ActivityScreen(
    onEvent: (String) -> Unit,
    onManage: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ActivityViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onRefresh() }
    ActivityContent(
        uiState = state,
        onSection = viewModel::onSectionSelected,
        onRefresh = viewModel::onRefresh,
        onMoreOwn = viewModel::onLoadMoreOwn,
        onMoreRegistrations = viewModel::onLoadMoreRegistrations,
        onEvent = onEvent,
        onManage = onManage,
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun ActivityScreenPreview() {
    SportMateTheme { ActivityContent(ActivityUiState(), {}, {}, {}, {}, {}, {}) }
}
