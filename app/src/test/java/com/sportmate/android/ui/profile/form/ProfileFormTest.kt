package com.sportmate.android.ui.profile.form

import com.sportmate.android.R
import com.sportmate.android.domain.model.ProfileUpdateBo
import com.sportmate.android.domain.model.ResidenceUpdateBo
import com.sportmate.android.ui.profile.ProfileTestFixtures
import com.sportmate.android.ui.profile.ProfileTestFixtures.CURRENT_PASSWORD
import com.sportmate.android.ui.profile.ProfileTestFixtures.NEW_PASSWORD
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class ProfileFormTest {
    private val citizen = ProfileTestFixtures.citizen
    private val form = citizen.toProfileForm().copy(firstName = "Updated")
    private val credentials = ProfileCredentials(CURRENT_PASSWORD, NEW_PASSWORD, NEW_PASSWORD)

    @Test
    fun unchangedFieldsAreNotSentInPatch() {
        assertEquals(ProfileUpdateBo(firstName = "Updated"), form.toBo(citizen))
        assertNull(form.validationError(citizen))
        assertEquals(R.string.profile_no_changes, citizen.toProfileForm().validationError(citizen))
    }

    @Test
    fun namesRespectContractLengthAndNotBlank() {
        assertNull(form.copy(firstName = "a".repeat(100)).validationError(citizen))
        assertEquals(R.string.register_invalid_first_name, form.copy(firstName = "a".repeat(101)).validationError(citizen))
        assertEquals(R.string.register_invalid_last_name, form.copy(lastName = " ").validationError(citizen))
    }

    @Test
    fun freeTextDoesNotReplaceResidence() {
        assertEquals(R.string.register_location_required, form.copy(locationQuery = "Elche").validationError(citizen))
        assertNull(form.toBo(citizen).residence)
    }

    @Test
    fun municipalityIsRequiredAndLocalityAndPostalCodeAreOptional() {
        val municipality = ProfileTestFixtures.residence.copy(localityId = null, localityName = null)
        val edited = form.copy(location = municipality)
        assertNull(edited.validationError(citizen))
        assertEquals(ResidenceUpdateBo(2L, null, null), edited.toBo(citizen).residence)
        assertEquals(R.string.register_location_required, edited.copy(location = municipality.copy(municipalityId = 0L)).validationError(citizen))
        assertEquals(R.string.register_location_required, edited.copy(location = municipality.copy(localityId = 0L)).validationError(citizen))
    }

    @Test
    fun postalCodeMustBelongToSelectedTerritory() {
        val edited = form.copy(location = ProfileTestFixtures.residence, postalCode = ProfileTestFixtures.POSTAL)
        assertNull(edited.validationError(citizen))
        assertEquals(ResidenceUpdateBo(2L, 3L, ProfileTestFixtures.POSTAL), edited.toBo(citizen).residence)
        assertEquals(R.string.register_invalid_postal, edited.copy(postalCode = "1234").validationError(citizen))
        assertEquals(R.string.register_invalid_postal, edited.copy(postalCode = "99999").validationError(citizen))
    }

    @Test
    fun currentPasswordAndNewPasswordHaveDifferentMinimums() {
        assertNull(credentials.passwordError())
        assertNull(credentials.copy(currentPassword = "a").passwordError())
        assertEquals(R.string.profile_invalid_current_password, credentials.copy(currentPassword = " ").passwordError())
        assertEquals(R.string.register_invalid_password, credentials.copy(newPassword = "short", confirmation = "short").passwordError())
    }

    @Test
    fun bcryptUtf8LimitAndMalformedCredentialsAreRejected() {
        val limit = "é".repeat(36)
        val excessive = "é".repeat(37)
        assertNull(credentials.copy(newPassword = limit, confirmation = limit).passwordError())
        assertEquals(R.string.register_invalid_password, credentials.copy(newPassword = excessive, confirmation = excessive).passwordError())
        assertEquals(R.string.profile_invalid_current_password, credentials.copy(currentPassword = excessive).passwordError())
        assertEquals(R.string.profile_invalid_current_password, credentials.copy(currentPassword = "abc\u0000").passwordError())
    }

    @Test
    fun passwordMustMatchConfirmationAndDifferFromCurrent() {
        assertEquals(R.string.register_password_mismatch, credentials.copy(confirmation = "Different123!").passwordError())
        assertEquals(R.string.profile_password_unchanged, credentials.copy(newPassword = CURRENT_PASSWORD, confirmation = CURRENT_PASSWORD).passwordError())
        assertEquals(NEW_PASSWORD, credentials.toBo().newPassword)
        assertFalse(credentials.toString().contains(CURRENT_PASSWORD))
        assertFalse(credentials.toString().contains(NEW_PASSWORD))
    }

    @Test
    fun deletionRequiresPasswordAndExplicitConfirmation() {
        assertEquals(R.string.profile_confirm_deletion_required, credentials.deletionError())
        assertEquals(R.string.profile_invalid_current_password, credentials.copy(currentPassword = "", deletionConfirmed = true).deletionError())
        assertNull(credentials.copy(deletionConfirmed = true).deletionError())
    }
}
