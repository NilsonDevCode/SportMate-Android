package com.sportmate.android.ui.register.components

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateFormActions
import com.sportmate.android.core.components.SportMateLogoWithName
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.ui.register.RegisterUiState
import com.sportmate.android.ui.register.form.RegisterForm

@Composable
fun RegisterContent(
    uiState: RegisterUiState,
    onFieldChange: (RegisterForm.Field, String) -> Unit,
    onTogglePassword: () -> Unit,
    onToggleConfirmation: () -> Unit,
    onLocationQueryChange: (String) -> Unit,
    onSelectLocation: (LocationBo) -> Unit,
    onPostalChange: (String) -> Unit,
    onRetrySearch: () -> Unit,
    onLoadMore: () -> Unit,
    onSubmit: () -> Unit,
    onLogin: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val enabled = !uiState.submission.isSubmitting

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
                enabled = enabled,
                modifier = Modifier.align(Alignment.Start),
            ) {
                Text(
                    text = stringResource(R.string.navigation_back),
                )
            }

            SportMateLogoWithName()

            Text(
                text = stringResource(R.string.navigation_register_title),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineLarge,
            )

            Text(
                text = stringResource(R.string.register_subtitle),
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Start,
            )

            RegisterFields(
                form = uiState.form,
                onFieldChange = onFieldChange,
                onTogglePassword = onTogglePassword,
                onToggleConfirmation = onToggleConfirmation,
                enabled = enabled,
            )

            Text(
                text = stringResource(R.string.register_password_help),
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Start,
            )

            RegisterLocation(
                form = uiState.form,
                search = uiState.search,
                onQueryChange = onLocationQueryChange,
                onSelect = onSelectLocation,
                onPostalChange = onPostalChange,
                onRetry = onRetrySearch,
                onLoadMore = onLoadMore,
                enabled = enabled,
            )

            SportMateFormActions(
                primaryLabel = stringResource(R.string.navigation_register_title),
                secondaryLabel = stringResource(R.string.welcome_login),
                onSubmit = onSubmit,
                onSecondaryClick = onLogin,
                isSubmitting = uiState.submission.isSubmitting,
                retryRemainingSeconds = uiState.submission.retryRemainingSeconds,
                errorRes = uiState.submission.errorRes,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterContentPreview() {
    SportMateTheme {
        RegisterContent(
            uiState = RegisterUiState(),
            onFieldChange = { _, _ -> },
            onTogglePassword = {},
            onToggleConfirmation = {},
            onLocationQueryChange = {},
            onSelectLocation = {},
            onPostalChange = {},
            onRetrySearch = {},
            onLoadMore = {},
            onSubmit = {},
            onLogin = {},
            onBack = {},
        )
    }
}
