package com.sportmate.android.ui.activity.state

import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventRegistrationBo

data class ActivityRegistrationRow(
    val registration: EventRegistrationBo,
    val event: EventBo?,
)
