package com.sportmate.android.ui.explore.state

import com.sportmate.android.domain.model.EventFilterBo
import com.sportmate.android.domain.model.EventPageBo
import com.sportmate.android.domain.model.SportBo

internal class ExploreEventRequest(
    val filters: EventFilterBo,
    val previous: EventPageBo? = null,
    val sports: List<SportBo> = emptyList(),
)
