package com.sportmate.android.domain.model

const val DEFAULT_DARK_THEME = true

sealed interface ThemePreference {
    data object Loading : ThemePreference
    data object Unavailable : ThemePreference
    data class Ready(val enabled: Boolean) : ThemePreference

    val darkTheme: Boolean
        get() = (this as? Ready)?.enabled ?: DEFAULT_DARK_THEME
}
