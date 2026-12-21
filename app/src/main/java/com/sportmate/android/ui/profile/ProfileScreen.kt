package com.sportmate.android.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import androidx.compose.foundation.layout.fillMaxWidth
import com.sportmate.android.core.components.SportMateLoading
import com.sportmate.android.core.components.SportMateSecondaryButton
import com.sportmate.android.core.theme.SportMateTheme

@Composable
fun ProfileScreen(
    firstName: String,
    isWorking: Boolean,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.screen_horizontal_padding)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_l)),
    ) {
        Text(
            text = firstName,
            style = MaterialTheme.typography.headlineLarge,
        )
        if (isWorking) SportMateLoading(text = stringResource(R.string.auth_loading))
        SportMateSecondaryButton(
            text = stringResource(R.string.session_logout),
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isWorking,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    SportMateTheme {
        ProfileScreen(firstName = stringResource(R.string.preview_first_name), isWorking = false, onLogout = {})
    }
}
