package com.sportmate.android.ui.activity.state

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventStatus
import com.sportmate.android.domain.model.RegistrationStatus
import com.sportmate.android.domain.model.mergeLatest
import kotlin.time.Instant

internal fun EventBo.isHistorical(now: Instant): Boolean =
    status == EventStatus.CANCELLED || status == EventStatus.COMPLETED

// A missing event detail is not evidence that the event has ended.
internal fun ActivityRegistrationRow.isHistorical(now: Instant): Boolean =
    registration.status == RegistrationStatus.CANCELLED || event?.isHistorical(now) == true

internal fun ActivityRegistrationRow.isOrganizerRegistration(citizenId: String?): Boolean =
    citizenId != null && event?.organizerUserId == citizenId

internal fun <T, K> List<T>.mergePage(next: List<T>, key: (T) -> K): List<T> =
    mergeLatest(next, key)
