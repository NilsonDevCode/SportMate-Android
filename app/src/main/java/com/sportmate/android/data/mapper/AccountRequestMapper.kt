package com.sportmate.android.data.mapper

import com.sportmate.android.data.dto.ChangePasswordRequestDto
import com.sportmate.android.data.dto.UpdateUserProfileRequestDto
import com.sportmate.android.data.dto.UserResidenceRequestDto
import com.sportmate.android.domain.model.PasswordChangeBo
import com.sportmate.android.domain.model.ProfileUpdateBo
import com.sportmate.android.domain.model.ResidenceUpdateBo

internal fun ProfileUpdateBo.toDto(): UpdateUserProfileRequestDto = UpdateUserProfileRequestDto(
    firstName = firstName,
    lastName = lastName,
    residence = residence?.toDto(),
)

internal fun ResidenceUpdateBo.toDto(): UserResidenceRequestDto = UserResidenceRequestDto(
    municipalityId = municipalityId,
    localityId = localityId,
    postalCode = postalCode,
)

internal fun PasswordChangeBo.toDto(): ChangePasswordRequestDto = ChangePasswordRequestDto(
    currentPassword = currentPassword,
    newPassword = newPassword,
    newPasswordConfirmation = newPasswordConfirmation,
)
