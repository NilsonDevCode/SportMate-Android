package com.sportmate.android.ui.register.form

import androidx.annotation.StringRes

private const val NO_REMAINING_TIME = 0L

data class RegisterSubmission(
    val isSubmitting: Boolean = false,
    val retryRemainingSeconds: Long = NO_REMAINING_TIME,
    @StringRes val errorRes: Int? = null,
) {
    val isRateLimited: Boolean
        get() = retryRemainingSeconds > NO_REMAINING_TIME

    val canSubmit: Boolean
        get() = !isSubmitting && !isRateLimited
}