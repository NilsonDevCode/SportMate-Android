package com.sportmate.android.ui.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateFormError
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.profile.state.ProfileAction
import com.sportmate.android.ui.profile.state.ProfileSubmission

@Composable
internal fun ProfileFeedbackContent(
    submission: ProfileSubmission,
    isRetryBlocked: Boolean,
    enabled: Boolean,
    onAction: (ProfileAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
        submission.errorRes?.let { SportMateFormError(messageRes = it) }
        submission.messageRes?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.primary) }
        if (isRetryBlocked) Text(stringResource(R.string.auth_wait_retry), color = MaterialTheme.colorScheme.error)
        if (submission.needsReload) {
            Text(stringResource(R.string.profile_reload_required), color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = { onAction(ProfileAction.Refresh) }, modifier = Modifier.fillMaxWidth(), enabled = enabled && !isRetryBlocked) {
                Text(stringResource(R.string.profile_refresh))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileFeedbackContentPreview() {
    SportMateTheme { ProfileFeedbackContent(ProfileSubmission(needsReload = true), false, true, {}) }
}
