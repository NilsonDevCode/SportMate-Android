package com.sportmate.android.ui.session.messages

import com.sportmate.android.R
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.SessionState

internal fun NetworkFailure.Kind.messageRes(): Int = when (this) {
    NetworkFailure.Kind.OFFLINE -> R.string.auth_error_offline
    NetworkFailure.Kind.TIMEOUT -> R.string.auth_error_timeout
    NetworkFailure.Kind.CONNECTION -> R.string.auth_error_connection
    NetworkFailure.Kind.SERIALIZATION -> R.string.auth_error_serialization
    NetworkFailure.Kind.VALIDATION -> R.string.auth_error_validation
    NetworkFailure.Kind.UNAUTHORIZED -> R.string.auth_error_unauthorized
    NetworkFailure.Kind.FORBIDDEN -> R.string.auth_error_forbidden
    NetworkFailure.Kind.NOT_FOUND -> R.string.auth_error_not_found
    NetworkFailure.Kind.CONFLICT -> R.string.auth_error_conflict
    NetworkFailure.Kind.THROTTLED -> R.string.auth_error_throttled
    NetworkFailure.Kind.SERVER -> R.string.auth_error_server
    NetworkFailure.Kind.STORAGE -> R.string.auth_error_storage
    NetworkFailure.Kind.UNEXPECTED -> R.string.auth_error_unexpected
}

internal fun SessionState.Notice.messageRes(): Int = when (this) {
    SessionState.Notice.SIGN_IN_AGAIN -> R.string.session_sign_in_again
    SessionState.Notice.REMOTE_LOGOUT_UNCONFIRMED -> R.string.session_remote_logout_unconfirmed
    SessionState.Notice.NOT_CITIZEN -> R.string.session_not_citizen
    SessionState.Notice.STORAGE_ERROR -> R.string.auth_error_storage
    SessionState.Notice.PASSWORD_CHANGED -> R.string.profile_password_changed
    SessionState.Notice.ACCOUNT_DELETED -> R.string.profile_account_deleted
    SessionState.Notice.ACCOUNT_CHANGE_UNCERTAIN -> R.string.profile_account_uncertain
}
