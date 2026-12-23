package com.sportmate.android.ui.activity.history

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
internal fun EventHistoryScreen(onEvent: (String) -> Unit, viewModel: EventHistoryViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    EventHistoryContent(state, onEvent, viewModel::refresh, viewModel::more, viewModel::filter,
        viewModel::toggle, viewModel::request, viewModel::dismiss, viewModel::confirm)
}
