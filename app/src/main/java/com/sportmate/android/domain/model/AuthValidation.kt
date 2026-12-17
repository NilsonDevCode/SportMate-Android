package com.sportmate.android.domain.model

private const val FIRST_CHARACTER_INDEX = 0
private const val NULL_CHARACTER = '\u0000'
private const val EMAIL_MAX_LENGTH = 254
private const val NAME_MAX_LENGTH = 100
private const val PASSWORD_MIN_LENGTH = 8
private const val PASSWORD_MAX_UTF8_BYTES = 72
private const val EMAIL_PATTERN = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
private const val POSTAL_PATTERN = "^[0-9]{5}$"

object AuthValidation {
    private val emailRegex = Regex(EMAIL_PATTERN)
    private val postalRegex = Regex(POSTAL_PATTERN)

    fun isEmailValid(value: String): Boolean = value.length <= EMAIL_MAX_LENGTH && emailRegex.matches(value)
    fun isNameValid(value: String): Boolean = value.isNotBlank() && value.length <= NAME_MAX_LENGTH
    fun isNewPasswordValid(value: String): Boolean =
        value.codePoints().anyMatch { !Character.isWhitespace(it) } &&
            NULL_CHARACTER !in value &&
            Charsets.UTF_8.newEncoder().canEncode(value) &&
            value.codePointCount(FIRST_CHARACTER_INDEX, value.length) >= PASSWORD_MIN_LENGTH &&
            value.toByteArray(Charsets.UTF_8).size <= PASSWORD_MAX_UTF8_BYTES
    fun isPostalCodeValid(value: String): Boolean = postalRegex.matches(value)
}
