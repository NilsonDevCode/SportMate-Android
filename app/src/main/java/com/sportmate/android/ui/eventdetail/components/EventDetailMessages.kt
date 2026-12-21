package com.sportmate.android.ui.eventdetail.components

import com.sportmate.android.R
import com.sportmate.android.domain.model.RegistrationStatus
import com.sportmate.android.ui.eventdetail.state.EventDetailAction

internal fun RegistrationStatus.labelRes(): Int = when (this) {
    RegistrationStatus.CONFIRMED -> R.string.detail_confirmed
    RegistrationStatus.CANCELLED -> R.string.detail_cancelled
    RegistrationStatus.PENDING_RECONFIRMATION -> R.string.detail_pending
}

internal fun EventDetailAction.successRes(): Int = when (this) {
    EventDetailAction.REGISTER -> R.string.detail_registered_success
    EventDetailAction.CANCEL -> R.string.detail_cancelled_success
    EventDetailAction.RECONFIRM -> R.string.detail_reconfirmed_success
}
