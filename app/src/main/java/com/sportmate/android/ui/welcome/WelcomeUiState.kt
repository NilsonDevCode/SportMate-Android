package com.sportmate.android.ui.welcome

data class WelcomeUiState(
    val pendingNavigation: NavigationAction? = null,
) {
    enum class NavigationAction {
        REGISTER,
        LOGIN,
    }
}
