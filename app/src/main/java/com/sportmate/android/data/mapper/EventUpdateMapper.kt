package com.sportmate.android.data.mapper

import com.sportmate.android.data.dto.EventRequestDto
import com.sportmate.android.domain.model.EventUpdateBo

internal fun EventUpdateBo.toDto(): EventRequestDto =
    event.toDto().copy(changeReason = changeReason)
