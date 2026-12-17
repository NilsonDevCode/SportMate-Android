package com.sportmate.android.domain.model

class NetworkFailure(
    val kind: Kind,
    val status: Int? = null,
    val code: String? = null,
    val invalidFields: List<String> = emptyList(),
    val retryAfterMillis: Long = 0L,
) : Exception() {
    enum class Kind {
        OFFLINE,
        TIMEOUT,
        CONNECTION,
        SERIALIZATION,
        VALIDATION,
        UNAUTHORIZED,
        FORBIDDEN,
        NOT_FOUND,
        CONFLICT,
        THROTTLED,
        SERVER,
        STORAGE,
        UNEXPECTED,
    }
}
