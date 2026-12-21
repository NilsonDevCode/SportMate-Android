package com.sportmate.android.ui.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMatePasswordField
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.profile.state.ProfileAction
import com.sportmate.android.ui.profile.state.ProfileDraft
import com.sportmate.android.ui.profile.state.ProfileEditor

@Composable
internal fun ProfileCredentialsEditor(
    draft: ProfileDraft,
    enabled: Boolean,
    onAction: (ProfileAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val fields = draft.credentials
    val deleting = draft.editor == ProfileEditor.DELETE
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_m))) {
        Text(stringResource(if (deleting) R.string.profile_delete_account else R.string.profile_change_password), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(if (deleting) R.string.profile_delete_warning else R.string.profile_password_session_warning),
            color = if (deleting) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
        SportMatePasswordField(fields.currentPassword, stringResource(R.string.profile_current_password), fields.currentVisible,
            { onAction(ProfileAction.CurrentPasswordChanged(it)) }, { onAction(ProfileAction.ToggleCurrentVisibility) }, enabled = enabled)
        if (deleting) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = fields.deletionConfirmed, onCheckedChange = { onAction(ProfileAction.ConfirmDeletion(it)) }, enabled = enabled)
                Text(stringResource(R.string.profile_confirm_deletion), style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            SportMatePasswordField(fields.newPassword, stringResource(R.string.profile_new_password), fields.newVisible,
                { onAction(ProfileAction.NewPasswordChanged(it)) }, { onAction(ProfileAction.ToggleNewVisibility) }, enabled = enabled)
            SportMatePasswordField(fields.confirmation, stringResource(R.string.register_confirmation), fields.confirmationVisible,
                { onAction(ProfileAction.ConfirmationChanged(it)) }, { onAction(ProfileAction.ToggleConfirmationVisibility) }, enabled = enabled)
            Text(stringResource(R.string.register_password_help), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileCredentialsEditorPreview() {
    SportMateTheme { ProfileCredentialsEditor(ProfileDraft(editor = ProfileEditor.DELETE), true, {}) }
}
