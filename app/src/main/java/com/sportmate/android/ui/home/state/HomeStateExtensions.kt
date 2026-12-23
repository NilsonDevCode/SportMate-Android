package com.sportmate.android.ui.home.state

import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.domain.model.EventFilterBo
import com.sportmate.android.domain.model.EventPageBo
import com.sportmate.android.domain.model.EventStatus
import com.sportmate.android.domain.model.mergeLatest
import com.sportmate.android.ui.home.HomeUiState

internal fun CitizenBo.toResidenceFilter(): EventFilterBo = EventFilterBo(
    municipalityId = municipalityId,
    localityId = localityId,
    status = EventStatus.PUBLISHED,
)

internal fun HomeRequest?.initialState(): HomeUiState = HomeUiState(
    page = this?.previous,
    sports = this?.sports.orEmpty(),
    isLoadingMore = this?.previous != null,
)

internal fun HomeResult.forRequest(current: HomeRequest?): HomeResult =
    if (request === current) this else HomeResult(current, current.initialState())

internal fun EventPageBo.withPrevious(previous: EventPageBo?): EventPageBo =
    if (previous == null) this else copy(
        events = previous.events.mergeLatest(events) { it.id },
    )
