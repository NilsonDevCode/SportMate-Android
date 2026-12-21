package com.sportmate.android.domain.repository

import com.sportmate.android.domain.model.CreationAttempt
import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventCreationBo
import kotlinx.coroutines.flow.Flow

interface EventCreationRepository {
    val creationAttempt: Flow<CreationAttempt>
    fun acknowledgeCreationOutcome()
    suspend fun createEvent(event: EventCreationBo): EventBo
}
