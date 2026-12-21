package com.sportmate.android.data.mapper

import com.sportmate.android.data.dto.EventPageDto
import com.sportmate.android.domain.model.EventPageBo

internal fun EventPageDto.toBo(): EventPageBo = EventPageBo(
    events = events.map { it.toBo() },
    page = page,
    totalPages = totalPages,
    totalElements = totalElements,
)
