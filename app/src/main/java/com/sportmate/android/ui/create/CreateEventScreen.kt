package com.sportmate.android.ui.create

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.create.components.CreateEventContent

@Composable
fun CreateEventScreen(
    modifier: Modifier = Modifier,
    viewModel: CreateEventViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler(enabled = state.submission.isSubmitting) { }
    CreateEventContent(
        uiState = state,
        onChange = viewModel::onFormChanged,
        onSelectLocation = viewModel::onLocationSelected,
        onSearchLocations = viewModel::onSearchLocations,
        onRetrySports = viewModel::onRetrySports,
        onSubmit = viewModel::onSubmit,
        onAcknowledge = viewModel::onAcknowledgeUncertainOutcome,
        onStartAnother = viewModel::onStartAnotherEvent,
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun CreateEventScreenPreview() {
    SportMateTheme {
        CreateEventContent(CreateEventUiState(), {}, {}, {}, {}, {}, {}, {})
    }
}
