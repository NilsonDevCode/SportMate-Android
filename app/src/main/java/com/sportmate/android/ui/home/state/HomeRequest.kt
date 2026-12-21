package com.sportmate.android.ui.home.state

import com.sportmate.android.domain.model.EventFilterBo
import com.sportmate.android.domain.model.EventPageBo
import com.sportmate.android.domain.model.SportBo

internal class HomeRequest(
    val citizenId: String,
    val filters: EventFilterBo,
    val previous: EventPageBo? = null,
    val sports: Map<Long, SportBo> = emptyMap(),
)
