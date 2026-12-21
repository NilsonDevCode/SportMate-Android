package com.sportmate.android.data.mapper

import com.sportmate.android.data.dto.RegistrationDto
import com.sportmate.android.domain.model.EventRegistrationBo
import com.sportmate.android.domain.model.RegistrationStatus
import kotlin.time.Instant

internal fun RegistrationDto.toBo(): EventRegistrationBo = EventRegistrationBo(
    id = id,
    eventId = eventId,
    status = RegistrationStatus.valueOf(status.name),
    registeredAt = Instant.parse(registeredAt),
    updatedAt = Instant.parse(updatedAt),
    userId = userId,
    reconfirmationRevision = reconfirmationRevision,
)
