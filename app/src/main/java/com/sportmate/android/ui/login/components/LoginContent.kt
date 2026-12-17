package com.sportmate.android.ui.login.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateFormActions
import com.sportmate.android.core.components.SportMateLogoWithName
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.login.LoginUiState

@Composable
fun LoginContent(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePassword: () -> Unit,
    onSubmit: () -> Unit,
    onRegister: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = dimensionResource(R.dimen.auth_content_max_width))
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.screen_horizontal_padding)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.spacing_m),
            ),
        ) {
            TextButton(
                onClick = onBack,
                enabled = !uiState.isSubmitting,
                modifier = Modifier.align(Alignment.Start),
            ) {
                Text(text = stringResource(R.string.navigation_back))
            }

            SportMateLogoWithName()

            Text(
                text = stringResource(R.string.welcome_login),
                style = MaterialTheme.typography.headlineLarge,
            )

            Text(
                text = stringResource(R.string.login_subtitle),
                style = MaterialTheme.typography.bodyMedium,
            )

            LoginFields(
                uiState = uiState,
                onEmailChange = onEmailChange,
                onPasswordChange = onPasswordChange,
                onTogglePassword = onTogglePassword,
            )

            SportMateFormActions(
                primaryLabel = stringResource(R.string.welcome_login),
                secondaryLabel = stringResource(R.string.login_register_link),
                onSubmit = onSubmit,
                onSecondaryClick = onRegister,
                isSubmitting = uiState.isSubmitting,
                retryRemainingSeconds = uiState.retryRemainingSeconds,
                errorRes = uiState.errorRes,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginContentPreview() {
    SportMateTheme {
        LoginContent(
            uiState = LoginUiState(),
            onEmailChange = {},
            onPasswordChange = {},
            onTogglePassword = {},
            onSubmit = {},
            onRegister = {},
            onBack = {},
        )
    }
}