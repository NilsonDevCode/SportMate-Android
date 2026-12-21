package com.sportmate.android.ui.activity.manage.state

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventOrganizerType
import com.sportmate.android.domain.model.EventStatus
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.domain.model.isMutationOutcomeUncertain
import kotlin.time.Instant

internal fun EventBo.canManage(session: SessionState, now: Instant): Boolean =
    session is SessionState.Authenticated && organizerType == EventOrganizerType.PRIVATE &&
        organizerUserId == session.citizen.id && status == EventStatus.PUBLISHED && startsAt > now

// A conflict or uncertain response requires a fresh authoritative read, never a replay.
internal fun NetworkFailure.Kind.requiresReload(): Boolean = isMutationOutcomeUncertain() || when (this) {
    NetworkFailure.Kind.CONFLICT, NetworkFailure.Kind.UNAUTHORIZED,
    NetworkFailure.Kind.FORBIDDEN, NetworkFailure.Kind.NOT_FOUND -> true
    else -> false
}
