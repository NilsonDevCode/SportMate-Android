package com.sportmate.android.ui.welcome

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.welcome.components.WelcomeContent

@Composable
fun WelcomeScreen(
    onNavigateToRegister: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WelcomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.pendingNavigation) {
        val action = uiState.pendingNavigation ?: return@LaunchedEffect
        viewModel.onNavigationHandled()

        when (action) {
            WelcomeUiState.NavigationAction.REGISTER -> onNavigateToRegister()
            WelcomeUiState.NavigationAction.LOGIN -> onNavigateToLogin()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) { innerPadding ->
        WelcomeContent(
            onStartClick = viewModel::onStartClick,
            onLoginClick = viewModel::onLoginClick,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun WelcomeScreenPreview() {
    SportMateTheme {
        val previewViewModel = remember { WelcomeViewModel() }

        WelcomeScreen(
            onNavigateToRegister = {},
            onNavigateToLogin = {},
            viewModel = previewViewModel,
        )
    }
}
