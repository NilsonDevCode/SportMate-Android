package com.sportmate.android.ui.create.state

import com.sportmate.android.domain.model.EventBo

sealed interface CreateEventResult {
    data object Idle : CreateEventResult
    data object Submitting : CreateEventResult
    data object Uncertain : CreateEventResult
    data class Created(val event: EventBo) : CreateEventResult
}
