package com.sportmate.android.domain.model

const val MAX_HISTORY_SELECTION = 100

sealed interface EventHistoryMutation {
    data class Delete(val eventId: String) : EventHistoryMutation
    data class DeleteMultiple(val eventIds: Set<String>) : EventHistoryMutation
    data class Clear(val scope: EventHistoryScope) : EventHistoryMutation
}
