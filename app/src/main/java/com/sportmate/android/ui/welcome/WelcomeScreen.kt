package com.sportmate.android.ui.welcome

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.welcome.components.WelcomeContent

@Composable
fun WelcomeScreen(
    modifier: Modifier = Modifier,
    viewModel: WelcomeViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val authenticationPendingMessage = stringResource(
        R.string.welcome_authentication_pending,
    )

    LaunchedEffect(uiState.showAuthenticationPendingMessage, authenticationPendingMessage) {
        if (uiState.showAuthenticationPendingMessage) {
            snackbarHostState.showSnackbar(authenticationPendingMessage)
            viewModel.onAuthenticationPendingMessageShown()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
    ) { innerPadding ->
        WelcomeContent(
            onStartClick = viewModel::onAuthenticationRequested,
            onLoginClick = viewModel::onAuthenticationRequested,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WelcomeScreenPreview() {
    SportMateTheme {
        val previewViewModel = remember { WelcomeViewModel() }
        WelcomeScreen(viewModel = previewViewModel)
    }
}
