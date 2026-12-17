package com.sportmate.android.data.mapper

import com.sportmate.android.data.dto.RegisterRequestDto
import com.sportmate.android.data.dto.UserProfileDto
import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.RegistrationBo

internal fun RegistrationBo.toDto(): RegisterRequestDto = RegisterRequestDto(
    email = email,
    password = password,
    passwordConfirmation = passwordConfirmation,
    firstName = firstName,
    lastName = lastName,
    municipalityId = municipalityId,
    localityId = localityId,
    postalCode = postalCode,
)

internal fun UserProfileDto.toBo(): CitizenBo = CitizenBo(
    id = id,
    firstName = firstName,
    lastName = lastName,
    email = email,
    municipalityId = municipalityId,
    localityId = localityId,
    postalCode = postalCode,
)
