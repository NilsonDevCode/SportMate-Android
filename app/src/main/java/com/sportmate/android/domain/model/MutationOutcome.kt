package com.sportmate.android.domain.model

internal fun NetworkFailure.Kind.isMutationOutcomeUncertain(): Boolean = when (this) {
    NetworkFailure.Kind.OFFLINE,
    NetworkFailure.Kind.TIMEOUT,
    NetworkFailure.Kind.CONNECTION,
    NetworkFailure.Kind.SERIALIZATION,
    NetworkFailure.Kind.SERVER,
    NetworkFailure.Kind.STORAGE,
    NetworkFailure.Kind.UNEXPECTED -> true
    else -> false
}
