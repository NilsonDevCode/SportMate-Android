package com.sportmate.android.ui.register.components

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
import com.sportmate.android.ui.register.form.RegisterForm

@Composable
fun RegisterFields(
    form: RegisterForm,
    onFieldChange: (RegisterForm.Field, String) -> Unit,
    onTogglePassword: () -> Unit,
    onToggleConfirmation: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s)),
    ) {
        SportMateTextField(
            value = form.firstName, label = stringResource(R.string.register_first_name),
            onValueChange = { onFieldChange(RegisterForm.Field.FIRST_NAME, it) }, enabled = enabled,
        )
        SportMateTextField(
            value = form.lastName, label = stringResource(R.string.register_last_name),
            onValueChange = { onFieldChange(RegisterForm.Field.LAST_NAME, it) }, enabled = enabled,
        )
        SportMateTextField(
            value = form.email, label = stringResource(R.string.auth_email),
            onValueChange = { onFieldChange(RegisterForm.Field.EMAIL, it) },
            keyboardType = KeyboardType.Email, enabled = enabled,
        )
        SportMatePasswordField(
            value = form.password, label = stringResource(R.string.auth_password), visible = form.passwordVisible,
            onValueChange = { onFieldChange(RegisterForm.Field.PASSWORD, it) },
            onToggleVisibility = onTogglePassword, enabled = enabled,
        )
        SportMatePasswordField(
            value = form.passwordConfirmation, label = stringResource(R.string.register_confirmation),
            visible = form.confirmationVisible,
            onValueChange = { onFieldChange(RegisterForm.Field.CONFIRMATION, it) },
            onToggleVisibility = onToggleConfirmation, enabled = enabled,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterFieldsPreview() {
    SportMateTheme {
        RegisterFields(form = RegisterForm(), onFieldChange = { _, _ -> }, onTogglePassword = {}, onToggleConfirmation = {})
    }
}
