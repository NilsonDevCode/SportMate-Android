package com.sportmate.android.data.dto

import kotlinx.serialization.Serializable

@Serializable
class ChangePasswordRequestDto(
    val currentPassword: String,
    val newPassword: String,
    val newPasswordConfirmation: String,
)
