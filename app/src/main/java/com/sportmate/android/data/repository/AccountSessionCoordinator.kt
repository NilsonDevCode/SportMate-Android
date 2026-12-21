package com.sportmate.android.data.repository

import com.sportmate.android.data.dto.UserProfileDto
import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.SessionState

/** Account mutations and session publication share the same synchronization boundary. */
interface AccountSessionCoordinator {
    suspend fun refreshOwnProfile(): CitizenBo
    suspend fun updateOwnProfile(request: suspend (String) -> UserProfileDto): CitizenBo
    suspend fun endSessionAfterAccountMutation(notice: SessionState.Notice, request: suspend (String) -> Unit)
}
