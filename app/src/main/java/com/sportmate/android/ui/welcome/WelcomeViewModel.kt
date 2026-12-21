package com.sportmate.android.ui.welcome

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

@HiltViewModel
class WelcomeViewModel @Inject constructor() : ViewModel() {

    val uiState: StateFlow<WelcomeUiState>
        field = MutableStateFlow(WelcomeUiState())

    fun onStartClick() {
        uiState.update { state ->
            state.copy(
                pendingNavigation = WelcomeUiState.NavigationAction.REGISTER,
            )
        }
    }

    fun onLoginClick() {
        uiState.update { state ->
            state.copy(
                pendingNavigation = WelcomeUiState.NavigationAction.LOGIN,
            )
        }
    }

    fun onNavigationHandled() {
        uiState.update { state ->
            state.copy(pendingNavigation = null)
        }
    }
}
