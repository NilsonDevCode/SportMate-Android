package com.sportmate.android.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.ThemePreference
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

private const val FILE_NAME = "settings.preferences_pb"
private const val TEST_TIMEOUT_MILLIS = 10_000L
private const val OTHER_KEY = "unrelated_setting"
private const val OTHER_VALUE = "unchanged"

class ThemeRepositoryImplTest {
    @get:Rule val folder = TemporaryFolder()

    @Test
    fun newStoreDefaultsToDarkTheme() = runBlocking {
        withTimeout(TEST_TIMEOUT_MILLIS) {
            withStore(File(folder.root, FILE_NAME)) { store ->
                assertEquals(ThemePreference.Ready(true), ThemeRepositoryImpl(store).preference.first())
            }
        }
    }

    @Test
    fun themePersistsWhenStoreIsReopened() = runBlocking {
        withTimeout(TEST_TIMEOUT_MILLIS) {
            val file = File(folder.root, FILE_NAME)
            withStore(file) { store ->
                val repository = ThemeRepositoryImpl(store)
                repository.setDarkTheme(false)
                assertEquals(ThemePreference.Ready(false), repository.preference.first())
            }
            withStore(file) { store ->
                val repository = ThemeRepositoryImpl(store)
                assertEquals(ThemePreference.Ready(false), repository.preference.first())
                repository.setDarkTheme(true)
            }
            withStore(file) { store ->
                assertEquals(ThemePreference.Ready(true), ThemeRepositoryImpl(store).preference.first())
            }
        }
    }

    @Test
    fun themeChangePreservesOtherPreferences() = runBlocking {
        withTimeout(TEST_TIMEOUT_MILLIS) {
            withStore(File(folder.root, FILE_NAME)) { store ->
                val key = stringPreferencesKey(OTHER_KEY)
                store.edit { it[key] = OTHER_VALUE }
                ThemeRepositoryImpl(store).setDarkTheme(false)
                assertEquals(OTHER_VALUE, store.data.first()[key])
            }
        }
    }

    @Test
    fun readFailureIsExposedAndReadRecovers() = runTest {
        var attempts = 0
        val data = flow {
            if (attempts++ == 0) throw IOException()
            emit(emptyPreferences())
        }
        val repository = ThemeRepositoryImpl(FailingStore(data, IOException()))
        assertEquals(
            listOf(ThemePreference.Unavailable, ThemePreference.Ready(true)),
            repository.preference.take(2).toList(),
        )
    }

    @Test
    fun writeFailureIsReportedWithoutChangingTheme() = runTest {
        val repository = ThemeRepositoryImpl(FailingStore(flowOf(emptyPreferences()), IOException()))
        try {
            repository.setDarkTheme(false)
            fail("Expected a storage failure")
        } catch (failure: NetworkFailure) {
            assertEquals(NetworkFailure.Kind.STORAGE, failure.kind)
        }
        assertEquals(ThemePreference.Ready(true), repository.preference.first())
    }

    @Test
    fun cancelledWritePropagatesCancellation() = runTest {
        val repository = ThemeRepositoryImpl(FailingStore(flowOf(emptyPreferences()), CancellationException()))
        try {
            repository.setDarkTheme(false)
            fail("Expected cancellation")
        } catch (_: CancellationException) {
            // Cancellation is not a storage error.
        }
    }

    private suspend fun withStore(file: File, action: suspend (DataStore<Preferences>) -> Unit) {
        val job = SupervisorJob()
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) { file }
        try {
            action(store)
        } finally {
            job.cancelAndJoin()
        }
    }

    private class FailingStore(
        override val data: Flow<Preferences>,
        private val failure: Exception,
    ) : DataStore<Preferences> {
        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences = throw failure
    }
}
