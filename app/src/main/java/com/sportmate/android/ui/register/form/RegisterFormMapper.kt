package com.sportmate.android.ui.register.form

import com.sportmate.android.domain.model.LocationBo
import com.sportmate.android.domain.model.RegistrationBo

internal fun RegisterForm.toRegistrationBo(location: LocationBo): RegistrationBo =
    RegistrationBo(
        email = email.trim(),
        password = password,
        passwordConfirmation = passwordConfirmation,
        firstName = firstName.trim(),
        lastName = lastName.trim(),
        municipalityId = location.municipalityId,
        localityId = location.localityId,
        postalCode = postalCode.trim().ifEmpty { null },
    )
