package com.sportmate.android.ui.register

data class RegisterUiState(
    val form: RegisterForm = RegisterForm(),
    val search: LocationSearchState = LocationSearchState.Idle,
    val submission: RegisterSubmission = RegisterSubmission(),
)
