package com.sportmate.android.ui.profile.form

import com.sportmate.android.R
import com.sportmate.android.domain.model.AuthValidation
import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.ProfileUpdateBo

private const val MIN_ID = 1L
private const val MAX_PASSWORD_BYTES = 72
private const val NULL_CHARACTER = '\u0000'

internal fun ProfileForm.validationError(citizen: CitizenBo): Int? {
    val selected = location
    val postal = postalCode.trim()
    return when {
        !AuthValidation.isNameValid(firstName.trim()) -> R.string.register_invalid_first_name
        !AuthValidation.isNameValid(lastName.trim()) -> R.string.register_invalid_last_name
        selected == null && (locationQuery.isNotBlank() || postal.isNotEmpty()) -> R.string.register_location_required
        selected != null && (selected.municipalityId < MIN_ID ||
            selected.localityId?.let { it < MIN_ID } == true) -> R.string.register_location_required
        postal.isNotEmpty() && (!AuthValidation.isPostalCodeValid(postal) ||
            selected == null || postal !in selected.postalCodes) -> R.string.register_invalid_postal
        toBo(citizen) == ProfileUpdateBo() -> R.string.profile_no_changes
        else -> null
    }
}

internal fun ProfileCredentials.passwordError(): Int? = when {
    !isCurrentPasswordSupported(currentPassword) -> R.string.profile_invalid_current_password
    !AuthValidation.isNewPasswordValid(newPassword) -> R.string.register_invalid_password
    newPassword != confirmation -> R.string.register_password_mismatch
    currentPassword == newPassword -> R.string.profile_password_unchanged
    else -> null
}

internal fun ProfileCredentials.deletionError(): Int? = when {
    !isCurrentPasswordSupported(currentPassword) -> R.string.profile_invalid_current_password
    !deletionConfirmed -> R.string.profile_confirm_deletion_required
    else -> null
}

private fun isCurrentPasswordSupported(value: String): Boolean =
    value.codePoints().anyMatch { !Character.isWhitespace(it) } &&
        NULL_CHARACTER !in value && Charsets.UTF_8.newEncoder().canEncode(value) &&
        value.toByteArray(Charsets.UTF_8).size <= MAX_PASSWORD_BYTES
