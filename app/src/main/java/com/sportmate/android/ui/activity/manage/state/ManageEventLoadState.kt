package com.sportmate.android.ui.activity.manage.state

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SportBo

internal class ManageEventLoadRequest(val eventId: String)

internal data class ManageEventLoadState(
    val request: ManageEventLoadRequest? = null,
    val event: EventBo? = null,
    val sports: List<SportBo> = emptyList(),
    val isLoading: Boolean = true,
    val error: NetworkFailure.Kind? = null,
) {
    fun resolve(current: ManageEventLoadRequest?): ManageEventLoadState =
        if (request === current) this else ManageEventLoadState(current)
}
