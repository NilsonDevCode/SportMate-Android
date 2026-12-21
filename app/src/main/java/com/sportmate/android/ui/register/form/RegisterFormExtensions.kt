package com.sportmate.android.ui.register.form

import com.sportmate.android.domain.model.LocationBo

private const val EMPTY_TEXT = ""

internal fun RegisterForm.withField(
    field: RegisterForm.Field,
    value: String,
): RegisterForm = when (field) {
    RegisterForm.Field.FIRST_NAME -> copy(firstName = value)
    RegisterForm.Field.LAST_NAME -> copy(lastName = value)
    RegisterForm.Field.EMAIL -> copy(email = value)
    RegisterForm.Field.PASSWORD -> copy(password = value)
    RegisterForm.Field.CONFIRMATION -> copy(passwordConfirmation = value)
}

internal fun RegisterForm.withLocationQuery(value: String): RegisterForm = copy(
    locationQuery = value,
    selectedLocation = null,
    postalCode = EMPTY_TEXT,
)

internal fun RegisterForm.withSelectedLocation(location: LocationBo): RegisterForm {
    val matchedPostal = locationQuery.trim()
        .takeIf { code -> code in location.postalCodes }
        .orEmpty()

    return copy(
        selectedLocation = location,
        postalCode = matchedPostal,
    )
}
