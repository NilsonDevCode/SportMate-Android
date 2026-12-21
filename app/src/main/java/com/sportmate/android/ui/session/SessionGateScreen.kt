package com.sportmate.android.ui.session

import com.sportmate.android.ui.session.messages.messageRes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateFormError
import com.sportmate.android.core.components.SportMateLoading
import com.sportmate.android.core.components.SportMateLogoWithName
import com.sportmate.android.core.components.SportMatePrimaryButton
import com.sportmate.android.core.components.SportMateSecondaryButton
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SessionState

@Composable
fun SessionGateScreen(
    uiState: SessionUiState,
    onRetry: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .padding(dimensionResource(R.dimen.screen_horizontal_padding)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_l), Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SportMateLogoWithName()
            val state = uiState.session
            if (state is SessionState.Unavailable) {
                SportMateFormError(messageRes = state.reason.messageRes())
                SportMatePrimaryButton(
                    text = stringResource(R.string.auth_retry), onClick = onRetry,
                    modifier = Modifier.fillMaxWidth(), enabled = !uiState.isWorking,
                )
                SportMateSecondaryButton(
                    text = stringResource(R.string.session_logout), onClick = onLogout,
                    modifier = Modifier.fillMaxWidth(), enabled = !uiState.isWorking,
                )
            } else {
                SportMateLoading(text = stringResource(R.string.session_restoring))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SessionGateScreenPreview() {
    SportMateTheme {
        SessionGateScreen(
            uiState = SessionUiState(session = SessionState.Unavailable(NetworkFailure.Kind.OFFLINE)),
            onRetry = {}, onLogout = {},
        )
    }
}
