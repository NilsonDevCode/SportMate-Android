package com.sportmate.android.ui.profile

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.profile.components.ProfileContent
import com.sportmate.android.ui.profile.state.ProfileAction
import com.sportmate.android.ui.profile.state.ProfileEditor

@Composable
fun ProfileScreen(
    isWorking: Boolean,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler(enabled = state.draft.editor != ProfileEditor.NONE || state.submission.isWorking || isWorking) {
        if (!state.submission.isWorking && !isWorking) viewModel.onAction(ProfileAction.CloseEditor)
    }
    ProfileContent(state, isWorking, viewModel::onAction, onLogout, modifier)
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    SportMateTheme { ProfileContent(ProfileUiState(), false, {}, {}) }
}
