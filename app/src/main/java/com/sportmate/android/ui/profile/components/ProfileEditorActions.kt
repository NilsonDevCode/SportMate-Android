package com.sportmate.android.ui.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.profile.state.ProfileAction
import com.sportmate.android.ui.profile.state.ProfileEditor

@Composable
internal fun ProfileEditorActions(
    editor: ProfileEditor,
    canSubmit: Boolean,
    canClose: Boolean,
    onAction: (ProfileAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val deleting = editor == ProfileEditor.DELETE
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s))) {
        Button(
            onClick = { onAction(ProfileAction.Submit) }, modifier = Modifier.fillMaxWidth(), enabled = canSubmit,
            colors = if (deleting) ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError) else ButtonDefaults.buttonColors(),
        ) {
            Text(stringResource(when (editor) {
                ProfileEditor.DELETE -> R.string.profile_delete_definitively
                ProfileEditor.PASSWORD -> R.string.profile_change_password
                else -> R.string.profile_save_changes
            }))
        }
        OutlinedButton(onClick = { onAction(ProfileAction.CloseEditor) }, modifier = Modifier.fillMaxWidth(), enabled = canClose) {
            Text(stringResource(R.string.profile_cancel_edit))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileEditorActionsPreview() {
    SportMateTheme { ProfileEditorActions(ProfileEditor.PERSONAL, true, true, {}) }
}
