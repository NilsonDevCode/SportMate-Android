package com.sportmate.android.data.repository

import com.sportmate.android.data.dto.DeleteAccountRequestDto
import com.sportmate.android.data.mapper.toDto
import com.sportmate.android.data.remote.AccountApiService
import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.PasswordChangeBo
import com.sportmate.android.domain.model.ProfileUpdateBo
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.domain.repository.AccountRepository
import javax.inject.Inject

class AccountRepositoryImpl @Inject constructor(
    private val api: AccountApiService,
    private val auth: AccountSessionCoordinator,
) : AccountRepository {
    override suspend fun refreshProfile(): CitizenBo = auth.refreshOwnProfile()

    override suspend fun updateProfile(profile: ProfileUpdateBo): CitizenBo =
        auth.updateOwnProfile { authorization -> api.updateProfile(authorization, profile.toDto()) }

    override suspend fun changePassword(password: PasswordChangeBo) =
        auth.endSessionAfterAccountMutation(SessionState.Notice.PASSWORD_CHANGED) { authorization ->
            api.changePassword(authorization, password.toDto())
        }

    override suspend fun deleteAccount(currentPassword: String) =
        auth.endSessionAfterAccountMutation(SessionState.Notice.ACCOUNT_DELETED) { authorization ->
            api.deleteAccount(authorization, DeleteAccountRequestDto(currentPassword))
        }
}
