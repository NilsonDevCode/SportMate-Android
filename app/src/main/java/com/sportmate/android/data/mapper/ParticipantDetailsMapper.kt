package com.sportmate.android.data.mapper

import com.sportmate.android.data.dto.ParticipantDetailsPageDto
import com.sportmate.android.domain.model.ParticipantDetailsBo
import com.sportmate.android.domain.model.ParticipantDetailsPageBo
import com.sportmate.android.domain.model.RegistrationStatus

internal fun ParticipantDetailsPageDto.toBo(): ParticipantDetailsPageBo = ParticipantDetailsPageBo(
    items = items.map {
        ParticipantDetailsBo(
            registrationId = it.registrationId,
            firstName = it.firstName,
            lastName = it.lastName,
            status = RegistrationStatus.valueOf(it.status.name),
            canExpel = it.canExpel,
            municipalityName = it.municipalityName,
            localityName = it.localityName,
        )
    },
    page = page,
    totalPages = totalPages,
    totalElements = totalElements,
)
