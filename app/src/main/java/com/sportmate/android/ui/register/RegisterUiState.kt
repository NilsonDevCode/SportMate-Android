package com.sportmate.android.ui.register

import com.sportmate.android.ui.register.form.RegisterForm
import com.sportmate.android.ui.register.form.RegisterSubmission

data class RegisterUiState(
    val form: RegisterForm = RegisterForm(),
    val search: LocationSearchState = LocationSearchState.Idle,
    val submission: RegisterSubmission = RegisterSubmission(),
)
