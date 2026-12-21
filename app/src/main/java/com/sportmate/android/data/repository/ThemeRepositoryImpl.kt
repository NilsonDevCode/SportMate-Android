package com.sportmate.android.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.sportmate.android.data.local.PreferenceKeys
import com.sportmate.android.domain.model.DEFAULT_DARK_THEME
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.ThemePreference
import com.sportmate.android.domain.repository.ThemeRepository
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen

private const val READ_RETRY_DELAY_MILLIS = 5_000L

@Singleton
class ThemeRepositoryImpl @Inject constructor(
    private val store: DataStore<Preferences>,
) : ThemeRepository {
    override val preference: Flow<ThemePreference> = store.data
        .map<Preferences, ThemePreference> { preferences ->
            ThemePreference.Ready(preferences[PreferenceKeys.darkTheme] ?: DEFAULT_DARK_THEME)
        }.retryWhen { failure, _ ->
            if (failure !is IOException) return@retryWhen false
            emit(ThemePreference.Unavailable)
            delay(READ_RETRY_DELAY_MILLIS)
            true
        }.distinctUntilChanged()

    override suspend fun setDarkTheme(enabled: Boolean) {
        try {
            store.edit { it[PreferenceKeys.darkTheme] = enabled }
        } catch (_: IOException) {
            throw NetworkFailure(NetworkFailure.Kind.STORAGE)
        }
    }
}
