package com.sportmate.android.domain.model

sealed interface SessionState {
    data object Restoring : SessionState
    data class Unauthenticated(val notice: Notice? = null) : SessionState
    data class Authenticated(val citizen: CitizenBo) : SessionState
    data class Unavailable(val reason: NetworkFailure.Kind) : SessionState

    enum class Notice {
        SIGN_IN_AGAIN,
        REMOTE_LOGOUT_UNCONFIRMED,
        NOT_CITIZEN,
        STORAGE_ERROR,
        PASSWORD_CHANGED,
        ACCOUNT_DELETED,
        ACCOUNT_CHANGE_UNCERTAIN,
    }
}
