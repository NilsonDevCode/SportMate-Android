package com.sportmate.android.ui.welcome

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@HiltViewModel
class WelcomeViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(WelcomeUiState())
    val uiState: StateFlow<WelcomeUiState> = _uiState.asStateFlow()

    fun onAuthenticationRequested() {
        _uiState.update { state ->
            state.copy(showAuthenticationPendingMessage = true)
        }
    }

    fun onAuthenticationPendingMessageShown() {
        _uiState.update { state ->
            state.copy(showAuthenticationPendingMessage = false)
        }
    }
}
