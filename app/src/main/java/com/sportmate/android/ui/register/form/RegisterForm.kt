package com.sportmate.android.ui.register.form

import com.sportmate.android.domain.model.LocationBo

private const val EMPTY_TEXT = ""

/** Transient form; passwords are never saved to SavedStateHandle or disk. */
data class RegisterForm(
    val firstName: String = EMPTY_TEXT,
    val lastName: String = EMPTY_TEXT,
    val email: String = EMPTY_TEXT,
    val password: String = EMPTY_TEXT,
    val passwordConfirmation: String = EMPTY_TEXT,
    val passwordVisible: Boolean = false,
    val confirmationVisible: Boolean = false,
    val locationQuery: String = EMPTY_TEXT,
    val selectedLocation: LocationBo? = null,
    val postalCode: String = EMPTY_TEXT,
) {
    enum class Field {
        FIRST_NAME,
        LAST_NAME,
        EMAIL,
        PASSWORD,
        CONFIRMATION,
    }
}