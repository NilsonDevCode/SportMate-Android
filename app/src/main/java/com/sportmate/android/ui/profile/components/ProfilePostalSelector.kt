package com.sportmate.android.ui.profile.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.profile.state.ProfileAction

private const val NO_POSTAL_CODE = ""
private const val PREVIEW_POSTAL_CODE = "03201"

@Composable
internal fun ProfilePostalSelector(
    codes: List<String>,
    selected: String,
    enabled: Boolean,
    onAction: (ProfileAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
        Text(stringResource(R.string.register_postal_optional), style = MaterialTheme.typography.titleSmall)
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
            FilterChip(selected = selected.isEmpty(), onClick = { onAction(ProfileAction.PostalCodeChanged(NO_POSTAL_CODE)) },
                label = { Text(stringResource(R.string.profile_no_postal)) }, enabled = enabled)
            codes.distinct().sorted().forEach { code ->
                FilterChip(selected = selected == code, onClick = { onAction(ProfileAction.PostalCodeChanged(code)) },
                    label = { Text(code) }, enabled = enabled)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfilePostalSelectorPreview() {
    SportMateTheme { ProfilePostalSelector(listOf(PREVIEW_POSTAL_CODE), NO_POSTAL_CODE, true, {}) }
}
