package com.sportmate.android.domain.model

internal fun <T, K> List<T>.mergeLatest(next: List<T>, key: (T) -> K): List<T> =
    (this + next).associateBy(key).values.toList()
