package com.sportmate.android.core.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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

private const val NO_REMAINING_TIME = 0L
private const val PREVIEW_REMAINING_SECONDS = 272L

@Composable
fun SportMateFormActions(
    primaryLabel: String,
    secondaryLabel: String,
    onSubmit: () -> Unit,
    onSecondaryClick: () -> Unit,
    isSubmitting: Boolean,
    retryRemainingSeconds: Long,
    @StringRes errorRes: Int?,
    modifier: Modifier = Modifier,
) {
    val isRateLimited = retryRemainingSeconds > NO_REMAINING_TIME

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.spacing_s),
        ),
    ) {
        if (isRateLimited) {
            SportMateRetryCountdown(
                remainingSeconds = retryRemainingSeconds,
            )
        } else {
            errorRes?.let {
                SportMateFormError(messageRes = it)
            }
        }

        if (isSubmitting) {
            SportMateLoading(
                text = stringResource(R.string.auth_loading),
            )
        }

        SportMatePrimaryButton(
            text = primaryLabel,
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSubmitting && !isRateLimited,
        )

        TextButton(
            onClick = onSecondaryClick,
            enabled = !isSubmitting,
        ) {
            Text(text = secondaryLabel)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SportMateFormActionsPreview() {
    SportMateTheme {
        SportMateFormActions(
            primaryLabel = stringResource(R.string.welcome_login),
            secondaryLabel = stringResource(R.string.login_register_link),
            onSubmit = {},
            onSecondaryClick = {},
            isSubmitting = false,
            retryRemainingSeconds = PREVIEW_REMAINING_SECONDS,
            errorRes = null,
        )
    }
}