package com.sportmate.android.ui.profile.form

import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.PasswordChangeBo
import com.sportmate.android.domain.model.ProfileUpdateBo
import com.sportmate.android.domain.model.ResidenceUpdateBo

internal fun CitizenBo.toProfileForm(): ProfileForm = ProfileForm(firstName = firstName, lastName = lastName)

internal fun ProfileForm.toBo(citizen: CitizenBo): ProfileUpdateBo = ProfileUpdateBo(
    firstName = firstName.trim().takeIf { it != citizen.firstName },
    lastName = lastName.trim().takeIf { it != citizen.lastName },
    residence = location?.let {
        ResidenceUpdateBo(it.municipalityId, it.localityId, postalCode.trim().ifEmpty { null })
    }?.takeUnless {
        it.municipalityId == citizen.municipalityId && it.localityId == citizen.localityId &&
            it.postalCode == citizen.postalCode
    },
)

internal fun ProfileCredentials.toBo(): PasswordChangeBo = PasswordChangeBo(currentPassword, newPassword, confirmation)
