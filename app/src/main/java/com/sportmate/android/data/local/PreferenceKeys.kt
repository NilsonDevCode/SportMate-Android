package com.sportmate.android.data.local

import androidx.datastore.preferences.core.booleanPreferencesKey

internal object PreferenceKeys {
    const val DARK_THEME_NAME = "dark_theme"
    val darkTheme = booleanPreferencesKey(DARK_THEME_NAME)
}
