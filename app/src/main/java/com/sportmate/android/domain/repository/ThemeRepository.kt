package com.sportmate.android.domain.repository

import com.sportmate.android.domain.model.ThemePreference
import kotlinx.coroutines.flow.Flow

interface ThemeRepository {
    val preference: Flow<ThemePreference>
    suspend fun setDarkTheme(enabled: Boolean)
}
