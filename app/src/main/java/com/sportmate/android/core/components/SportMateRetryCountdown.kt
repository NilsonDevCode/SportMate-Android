package com.sportmate.android.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme

private const val SECONDS_PER_MINUTE = 60L
private const val PREVIEW_REMAINING_SECONDS = 272L

@Composable
fun SportMateRetryCountdown(
    remainingSeconds: Long,
    modifier: Modifier = Modifier,
) {
    val minutes = remainingSeconds / SECONDS_PER_MINUTE
    val seconds = remainingSeconds % SECONDS_PER_MINUTE

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.spacing_xxs),
        ),
    ) {
        Text(
            text = stringResource(R.string.auth_countdown_message),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )

        Text(
            text = stringResource(
                R.string.auth_countdown_format,
                minutes,
                seconds,
            ),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.headlineLarge,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SportMateRetryCountdownPreview() {
    SportMateTheme {
        SportMateRetryCountdown(
            remainingSeconds = PREVIEW_REMAINING_SECONDS,
        )
    }
}