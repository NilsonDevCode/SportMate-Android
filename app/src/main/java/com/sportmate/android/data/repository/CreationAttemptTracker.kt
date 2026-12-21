package com.sportmate.android.data.repository

import com.sportmate.android.domain.model.CreationAttempt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** No content or credentials are retained, only a per-account recovery flag in memory. */
internal class CreationAttemptTracker {
    private val entries = MutableStateFlow<Map<String, CreationAttempt>>(emptyMap())
    val states = entries.asStateFlow()

    fun begin(ownerId: String): Boolean {
        while (true) {
            val current = entries.value
            if (ownerId in current) return false
            if (entries.compareAndSet(current, current + (ownerId to CreationAttempt.SENDING))) return true
        }
    }

    fun finish(ownerId: String, uncertain: Boolean) {
        entries.update { current ->
            if (current[ownerId] != CreationAttempt.SENDING) current
            else if (uncertain) current + (ownerId to CreationAttempt.UNCERTAIN)
            else current - ownerId
        }
    }

    fun acknowledge(ownerId: String) {
        entries.update { current ->
            if (current[ownerId] == CreationAttempt.UNCERTAIN) current - ownerId else current
        }
    }
}
