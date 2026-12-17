package com.sportmate.android.ui.welcome.components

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
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMatePrimaryButton
import com.sportmate.android.core.components.SportMateSecondaryButton
import com.sportmate.android.core.theme.SportMateTheme

@Composable
fun WelcomeActions(
    onStartClick: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.spacing_s),
        ),
    ) {
        SportMatePrimaryButton(
            text = stringResource(R.string.welcome_start),
            onClick = onStartClick,
            modifier = Modifier.fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.welcome_login_prompt),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        SportMateSecondaryButton(
            text = stringResource(R.string.welcome_login),
            onClick = onLoginClick,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WelcomeActionsPreview() {
    SportMateTheme {
        WelcomeActions(
            onStartClick = {},
            onLoginClick = {},
        )
    }
}
