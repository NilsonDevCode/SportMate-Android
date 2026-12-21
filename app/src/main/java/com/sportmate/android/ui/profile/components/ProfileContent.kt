package com.sportmate.android.ui.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateLoading
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.profile.ProfileUiState
import com.sportmate.android.ui.profile.state.ProfileAction
import com.sportmate.android.ui.profile.state.ProfileEditor

@Composable
internal fun ProfileContent(
    state: ProfileUiState,
    isSessionWorking: Boolean,
    onAction: (ProfileAction) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val working = state.submission.isWorking || isSessionWorking
    val enabled = state.canEdit && !isSessionWorking
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.screen_horizontal_padding)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_l)),
    ) {
        if (state.citizen == null) {
            SportMateLoading(text = stringResource(R.string.session_restoring))
        } else {
            when (state.draft.editor) {
                ProfileEditor.NONE -> ProfileOverview(state, enabled, !working, onAction, onLogout)
                ProfileEditor.PERSONAL -> ProfilePersonalEditor(state, enabled, onAction)
                ProfileEditor.PASSWORD, ProfileEditor.DELETE -> ProfileCredentialsEditor(state.draft, enabled, onAction)
            }
            ProfileFeedbackContent(state.submission, state.isRetryBlocked, !working, onAction)
            if (state.draft.editor != ProfileEditor.NONE) {
                ProfileEditorActions(state.draft.editor, state.canSubmit && !isSessionWorking, !working, onAction)
            }
            if (working) SportMateLoading(text = stringResource(R.string.auth_loading))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileContentPreview() {
    SportMateTheme { ProfileContent(ProfileUiState(), false, {}, {}) }
}
