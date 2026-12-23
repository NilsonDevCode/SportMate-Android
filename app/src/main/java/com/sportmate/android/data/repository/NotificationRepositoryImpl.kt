package com.sportmate.android.data.repository

import com.sportmate.android.data.mapper.toBo
import com.sportmate.android.data.remote.AuthenticatedRequestExecutor
import com.sportmate.android.data.remote.NotificationApiService
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.NotificationFilter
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
    override suspend fun getNotifications(ownerId: String, page: Int, size: Int, filter: NotificationFilter): NotificationPageBo =
        auth.readAuthenticated { authorization ->
            requireOwner(ownerId)
            api.getNotifications(authorization, page, size, filter.name).toBo()
        }

    override suspend fun markRead(ownerId: String, notificationId: String): Unit =
        auth.writeAuthenticated { authorization ->
            requireOwner(ownerId)
            api.markRead(authorization, notificationId)
        }

    override suspend fun unreadCount(ownerId: String): Long = auth.readAuthenticated { authorization ->
        requireOwner(ownerId)
        api.unreadCount(authorization).unreadCount.also {
            if (it < 0L) throw NetworkFailure(NetworkFailure.Kind.SERIALIZATION)
        }
    }

    override suspend fun markAllRead(ownerId: String) = auth.writeAuthenticated { authorization ->
        requireOwner(ownerId)
        api.markAllRead(authorization)
    }

    override suspend fun deleteNotification(ownerId: String, notificationId: String) = auth.writeAuthenticated { authorization ->
        requireOwner(ownerId)
        api.deleteNotification(authorization, notificationId)
    }

    override suspend fun deleteRead(ownerId: String) = auth.writeAuthenticated { authorization ->
        requireOwner(ownerId)
        api.deleteRead(authorization)
    }

    private fun requireOwner(ownerId: String) {
        val current = auth.session.value as? SessionState.Authenticated
        if (current?.citizen?.id != ownerId) throw NetworkFailure(NetworkFailure.Kind.FORBIDDEN)
    }
}
