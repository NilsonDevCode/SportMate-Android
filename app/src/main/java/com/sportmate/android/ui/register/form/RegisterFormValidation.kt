package com.sportmate.android.ui.register.form

import com.sportmate.android.domain.model.AuthValidation
import com.sportmate.android.R

internal fun RegisterForm.validationErrorRes(): Int? {
    val postal = postalCode.trim()
    val location = selectedLocation

    return when {
        !AuthValidation.isNameValid(firstName.trim()) ->
            R.string.register_invalid_first_name

        !AuthValidation.isNameValid(lastName.trim()) ->
            R.string.register_invalid_last_name

        !AuthValidation.isEmailValid(email.trim()) ->
            R.string.auth_invalid_email

        !AuthValidation.isNewPasswordValid(password) ->
            R.string.register_invalid_password

        password != passwordConfirmation ->
            R.string.register_password_mismatch

        location == null ->
            R.string.register_location_required

        postal.isNotEmpty() &&
                (
                        !AuthValidation.isPostalCodeValid(postal) ||
                                postal !in location.postalCodes
                        ) ->
            R.string.register_invalid_postal

        else -> null
    }
}
