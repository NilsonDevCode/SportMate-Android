package com.sportmate.android.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidationTest {
    @Test
    fun validatesRequiredFields() {
        assertTrue(AuthValidation.isEmailValid("citizen@example.test"))
        assertFalse(AuthValidation.isEmailValid("invalid"))
        assertFalse(AuthValidation.isNameValid(" "))
        assertTrue(AuthValidation.isPostalCodeValid("03201"))
        assertFalse(AuthValidation.isPostalCodeValid("3201"))
    }

    @Test
    fun checksBcryptUtf8LimitNotOnlyCharacterCount() {
        assertTrue(AuthValidation.isNewPasswordValid("abcdefgh"))
        assertFalse(AuthValidation.isNewPasswordValid("abcdefg"))
        assertTrue(AuthValidation.isNewPasswordValid("a".repeat(72)))
        assertFalse(AuthValidation.isNewPasswordValid("a".repeat(73)))
        assertFalse(AuthValidation.isNewPasswordValid("\u00e1".repeat(37)))
    }
    @Test
    fun rejectsBlankNullAndMalformedUnicodePasswords() {
        assertFalse(AuthValidation.isNewPasswordValid("        "))
        assertFalse(AuthValidation.isNewPasswordValid("abcdefgh\u0000"))
        assertFalse(AuthValidation.isNewPasswordValid("abcdefgh\uD800"))
    }

    @Test
    fun countsUnicodeCodePointsAndUtf8Bytes() {
        val emoji = "\uD83D\uDE00"
        assertFalse(AuthValidation.isNewPasswordValid(emoji.repeat(7)))
        assertTrue(AuthValidation.isNewPasswordValid(emoji.repeat(8)))
        assertTrue(AuthValidation.isNewPasswordValid("\u00e9".repeat(36)))
        assertFalse(AuthValidation.isNewPasswordValid("\u00e9".repeat(37)))
    }
}
