package com.sportmate.android.ui.login

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.login.components.LoginContent

@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler(enabled = state.isSubmitting) { }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) { padding ->
        LoginContent(
            uiState = state,
            onEmailChange = viewModel::onEmailChange,
            onPasswordChange = viewModel::onPasswordChange,
            onTogglePassword = viewModel::onTogglePassword,
            onSubmit = viewModel::onSubmit,
            onRegister = onNavigateToRegister,
            onBack = onBack,
            modifier = Modifier.padding(padding).imePadding(),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    SportMateTheme {
        LoginContent(
            uiState = LoginUiState(),
            onEmailChange = {}, onPasswordChange = {}, onTogglePassword = {},
            onSubmit = {}, onRegister = {}, onBack = {},
        )
    }
}
