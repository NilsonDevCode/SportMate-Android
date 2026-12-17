package com.sportmate.android.ui.login

import androidx.annotation.StringRes

private const val EMPTY_TEXT = ""
private const val NO_REMAINING_TIME = 0L

data class LoginUiState(
    val email: String = EMPTY_TEXT,
    val password: String = EMPTY_TEXT,
    val passwordVisible: Boolean = false,
    val isSubmitting: Boolean = false,
    val retryRemainingSeconds: Long = NO_REMAINING_TIME,
    @StringRes val errorRes: Int? = null,
) {
    val isRateLimited: Boolean
        get() = retryRemainingSeconds > NO_REMAINING_TIME

    val canSubmit: Boolean
        get() = !isSubmitting && !isRateLimited
}