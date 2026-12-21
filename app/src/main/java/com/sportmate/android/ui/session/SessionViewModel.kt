package com.sportmate.android.ui.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.domain.usecase.ObserveSessionMutationUseCase
import com.sportmate.android.domain.usecase.SessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STOP_TIMEOUT_MILLIS = 5_000L

@HiltViewModel
class SessionViewModel @Inject constructor(
    private val auth: SessionUseCase,
    mutation: ObserveSessionMutationUseCase,
) : ViewModel() {
    private val operation = MutableStateFlow(false)

    val uiState: StateFlow<SessionUiState> = combine(auth.session, operation, mutation.inProgress) { session, working, mutating ->
        SessionUiState(session = session, isWorking = working || mutating)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = SessionUiState(session = auth.session.value),
    )

    init {
        onRetry()
    }

    fun onRetry() = runAction { auth.restore() }
    fun onLogout() = runAction { auth.logout() }
    fun onNoticeHandled() = auth.acknowledgeNotice()

    fun onResume() {
        if (auth.session.value is SessionState.Authenticated) runAction { auth.revalidateIfExpired() }
    }

    private fun runAction(action: suspend () -> Unit) {
        if (operation.value) return
        operation.value = true
        viewModelScope.launch {
            try {
                action()
            } finally {
                operation.value = false
            }
        }
    }
}
