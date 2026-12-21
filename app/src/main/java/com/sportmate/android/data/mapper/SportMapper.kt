package com.sportmate.android.data.mapper

import com.sportmate.android.data.dto.SportDto
import com.sportmate.android.domain.model.SportBo
import com.sportmate.android.domain.model.SportCategory

internal fun SportDto.toBo(): SportBo = SportBo(
    id = id,
    code = code,
    name = name,
    category = SportCategory.valueOf(category.name),
    categoryName = categoryName,
)
