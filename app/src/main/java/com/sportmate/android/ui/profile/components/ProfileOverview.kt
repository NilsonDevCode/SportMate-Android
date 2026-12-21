package com.sportmate.android.ui.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.ThemePreference
import com.sportmate.android.ui.profile.ProfileUiState
import com.sportmate.android.ui.profile.state.ProfileAction
import com.sportmate.android.ui.profile.state.ProfileEditor

private const val PREVIEW_ID = "00000000-0000-0000-0000-000000000001"
private const val PREVIEW_MUNICIPALITY_ID = 1L
private const val PREVIEW_POSTAL_CODE = "03201"

@Composable
internal fun ProfileOverview(
    state: ProfileUiState,
    canEdit: Boolean,
    canUseSettings: Boolean,
    onAction: (ProfileAction) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val citizen = state.citizen ?: return
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_m))) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.card_padding)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s)),
            ) {
                Text(stringResource(R.string.profile_full_name, citizen.firstName, citizen.lastName), style = MaterialTheme.typography.headlineSmall)
                Text(citizen.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                ProfileResidenceContent(citizen, state.residence)
            }
        }
        Text(stringResource(R.string.profile_account_section), style = MaterialTheme.typography.titleLarge)
        OutlinedButton(onClick = { onAction(ProfileAction.OpenEditor(ProfileEditor.PERSONAL)) }, modifier = Modifier.fillMaxWidth(), enabled = canEdit) {
            Text(stringResource(R.string.profile_edit_personal))
        }
        OutlinedButton(onClick = { onAction(ProfileAction.OpenEditor(ProfileEditor.PASSWORD)) }, modifier = Modifier.fillMaxWidth(), enabled = canEdit) {
            Text(stringResource(R.string.profile_change_password))
        }
        OutlinedButton(onClick = { onAction(ProfileAction.Refresh) }, modifier = Modifier.fillMaxWidth(), enabled = canUseSettings && !state.isRetryBlocked) {
            Text(stringResource(R.string.profile_refresh))
        }
        Text(stringResource(R.string.profile_appearance_section), style = MaterialTheme.typography.titleLarge)
        Card(shape = MaterialTheme.shapes.large) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.card_padding)),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_m)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.profile_dark_theme), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(when (state.themePreference) {
                            ThemePreference.Loading -> R.string.profile_theme_loading
                            ThemePreference.Unavailable -> R.string.profile_theme_read_failed
                            is ThemePreference.Ready -> R.string.profile_theme_help
                        }),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Switch(
                    checked = state.darkTheme,
                    onCheckedChange = { onAction(ProfileAction.ThemeChanged(it)) },
                    enabled = canUseSettings && state.themePreference is ThemePreference.Ready,
                )
            }
        }
        Text(stringResource(R.string.profile_session_section), style = MaterialTheme.typography.titleLarge)
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth(), enabled = canUseSettings) {
            Text(stringResource(R.string.session_logout))
        }
        TextButton(onClick = { onAction(ProfileAction.OpenEditor(ProfileEditor.DELETE)) }, modifier = Modifier.fillMaxWidth(), enabled = canEdit) {
            Text(stringResource(R.string.profile_delete_account), color = MaterialTheme.colorScheme.error)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileOverviewPreview() {
    SportMateTheme {
        val citizen = CitizenBo(PREVIEW_ID, stringResource(R.string.preview_first_name), stringResource(R.string.profile_preview_last_name),
            stringResource(R.string.profile_preview_email), PREVIEW_MUNICIPALITY_ID, null, PREVIEW_POSTAL_CODE)
        ProfileOverview(ProfileUiState(citizen = citizen), true, true, {}, {})
    }
}
