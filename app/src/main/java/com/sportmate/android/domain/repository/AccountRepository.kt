package com.sportmate.android.domain.repository

import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.PasswordChangeBo
import com.sportmate.android.domain.model.ProfileUpdateBo

interface AccountRepository {
    suspend fun refreshProfile(): CitizenBo
    suspend fun updateProfile(profile: ProfileUpdateBo): CitizenBo
    suspend fun changePassword(password: PasswordChangeBo)
    suspend fun deleteAccount(currentPassword: String)
}
