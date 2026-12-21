package com.sportmate.android.ui.activity.manage.state

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventOrganizerType
import com.sportmate.android.domain.model.EventStatus
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SessionState
import kotlin.time.Instant

internal fun EventBo.canManage(session: SessionState, now: Instant): Boolean =
    session is SessionState.Authenticated && organizerType == EventOrganizerType.PRIVATE &&
        organizerUserId == session.citizen.id && status == EventStatus.PUBLISHED && startsAt > now

// A conflict or uncertain response requires a fresh authoritative read, never a replay.
internal fun NetworkFailure.Kind.requiresReload(): Boolean = when (this) {
    NetworkFailure.Kind.CONFLICT, NetworkFailure.Kind.TIMEOUT, NetworkFailure.Kind.CONNECTION,
    NetworkFailure.Kind.OFFLINE, NetworkFailure.Kind.SERVER, NetworkFailure.Kind.SERIALIZATION,
    NetworkFailure.Kind.STORAGE, NetworkFailure.Kind.UNEXPECTED, NetworkFailure.Kind.UNAUTHORIZED,
    NetworkFailure.Kind.FORBIDDEN, NetworkFailure.Kind.NOT_FOUND -> true
    else -> false
}
