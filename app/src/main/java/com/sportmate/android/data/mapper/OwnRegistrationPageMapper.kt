package com.sportmate.android.data.mapper

import com.sportmate.android.data.dto.OwnRegistrationPageDto
import com.sportmate.android.domain.model.OwnRegistrationPageBo

internal fun OwnRegistrationPageDto.toBo(): OwnRegistrationPageBo = OwnRegistrationPageBo(
    items = items.map { it.toBo() },
    page = page,
    totalPages = totalPages,
    totalElements = totalElements,
)
