package com.sportmate.android.ui.activity.manage

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.activity.manage.components.ManageEventContent
import com.sportmate.android.ui.activity.manage.components.ManageEventHeader

@Composable
fun ManageEventScreen(
    eventId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ManageEventViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(eventId) { viewModel.onOpen(eventId) }
    BackHandler(enabled = state.submission.isSubmitting) { }
    Column(modifier = modifier.fillMaxSize()) {
        ManageEventHeader(onBack = onBack, enabled = !state.submission.isSubmitting)
        ManageEventContent(
            state, viewModel::onFieldsChanged, viewModel::onChangeReason, viewModel::onCancellationReason,
            viewModel::onSearchLocations, viewModel::onLocationSelected, viewModel::onSave,
            viewModel::onRequestCancellation, viewModel::onDismissCancellation, viewModel::onConfirmCancellation,
            viewModel::onReload, onBack, Modifier.weight(1f),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ManageEventScreenPreview() {
    SportMateTheme { ManageEventContent(ManageEventUiState(), {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}) }
}
