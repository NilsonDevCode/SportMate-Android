package com.sportmate.android.ui.profile.state

import com.sportmate.android.R
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.ui.session.messages.messageRes

internal fun ProfileOperation.successMessage(): Int? = when (this) {
    ProfileOperation.REFRESH -> R.string.profile_refreshed
    ProfileOperation.UPDATE -> R.string.profile_saved
    else -> null
}

internal fun ProfileOperation.errorMessage(failure: NetworkFailure): Int = when {
    this == ProfileOperation.THEME -> R.string.profile_theme_failed
    (this == ProfileOperation.CHANGE_PASSWORD || this == ProfileOperation.DELETE) &&
        failure.kind == NetworkFailure.Kind.UNAUTHORIZED -> R.string.profile_credentials_rejected
    else -> failure.kind.messageRes()
}
