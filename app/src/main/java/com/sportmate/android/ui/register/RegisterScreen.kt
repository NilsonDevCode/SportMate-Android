package com.sportmate.android.ui.register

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
import com.sportmate.android.ui.register.components.RegisterContent

@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler(enabled = state.submission.isSubmitting) { }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) { padding ->
        RegisterContent(
            uiState = state,
            onFieldChange = viewModel::onFieldChange,
            onTogglePassword = viewModel::onTogglePassword,
            onToggleConfirmation = viewModel::onToggleConfirmation,
            onLocationQueryChange = viewModel::onLocationQueryChange,
            onSelectLocation = viewModel::onSelectLocation,
            onPostalChange = viewModel::onPostalCodeChange,
            onRetrySearch = viewModel::onRetrySearch,
            onLoadMore = viewModel::onLoadMore,
            onSubmit = viewModel::onSubmit,
            onLogin = onNavigateToLogin,
            onBack = onBack,
            modifier = Modifier.padding(padding).imePadding(),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterScreenPreview() {
    SportMateTheme {
        RegisterContent(
            uiState = RegisterUiState(), onFieldChange = { _, _ -> },
            onTogglePassword = {}, onToggleConfirmation = {}, onLocationQueryChange = {},
            onSelectLocation = {}, onPostalChange = {}, onRetrySearch = {}, onLoadMore = {},
            onSubmit = {}, onLogin = {}, onBack = {},
        )
    }
}
