package com.sportmate.android.ui.profile.form

private const val EMPTY_TEXT = ""
private const val REDACTED = "ProfileCredentials[redacted]"

data class ProfileCredentials(
    val currentPassword: String = EMPTY_TEXT,
    val newPassword: String = EMPTY_TEXT,
    val confirmation: String = EMPTY_TEXT,
    val currentVisible: Boolean = false,
    val newVisible: Boolean = false,
    val confirmationVisible: Boolean = false,
    val deletionConfirmed: Boolean = false,
) {
    override fun toString(): String = REDACTED
}
