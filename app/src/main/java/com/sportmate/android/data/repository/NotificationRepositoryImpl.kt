package com.sportmate.android.data.repository

import com.sportmate.android.data.mapper.toBo
import com.sportmate.android.data.remote.AuthenticatedRequestExecutor
import com.sportmate.android.data.remote.NotificationApiService
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.NotificationPageBo
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.domain.repository.NotificationRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val api: NotificationApiService,
    private val auth: AuthenticatedRequestExecutor,
) : NotificationRepository {
    override suspend fun getNotifications(ownerId: String, page: Int, size: Int): NotificationPageBo =
        auth.readAuthenticated { authorization ->
            requireOwner(ownerId)
            api.getNotifications(authorization, page, size).toBo()
        }

    override suspend fun markRead(ownerId: String, notificationId: String): Unit =
        auth.writeAuthenticated { authorization ->
            requireOwner(ownerId)
            api.markRead(authorization, notificationId)
        }

    private fun requireOwner(ownerId: String) {
        val current = auth.session.value as? SessionState.Authenticated
        if (current?.citizen?.id != ownerId) throw NetworkFailure(NetworkFailure.Kind.FORBIDDEN)
    }
}
