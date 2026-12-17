package com.sportmate.android.ui.login.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMatePasswordField
import com.sportmate.android.core.components.SportMateTextField
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.login.LoginUiState

@Composable
fun LoginFields(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePassword: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s)),
    ) {
        SportMateTextField(
            value = uiState.email, label = stringResource(R.string.auth_email),
            onValueChange = onEmailChange, enabled = !uiState.isSubmitting,
            keyboardType = KeyboardType.Email,
        )
        SportMatePasswordField(
            value = uiState.password, label = stringResource(R.string.auth_password),
            visible = uiState.passwordVisible, onValueChange = onPasswordChange,
            onToggleVisibility = onTogglePassword, enabled = !uiState.isSubmitting,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginFieldsPreview() {
    SportMateTheme {
        LoginFields(uiState = LoginUiState(), onEmailChange = {}, onPasswordChange = {}, onTogglePassword = {})
    }
}
