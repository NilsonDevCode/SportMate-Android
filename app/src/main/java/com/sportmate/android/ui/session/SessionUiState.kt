package com.sportmate.android.ui.session

import com.sportmate.android.domain.model.SessionState

data class SessionUiState(
    val session: SessionState = SessionState.Restoring,
    val isWorking: Boolean = false,
)
