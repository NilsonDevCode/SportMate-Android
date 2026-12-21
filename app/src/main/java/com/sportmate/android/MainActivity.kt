package com.sportmate.android

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.DEFAULT_DARK_THEME
import com.sportmate.android.domain.model.ThemePreference
import com.sportmate.android.domain.usecase.ThemeUseCase
import com.sportmate.android.ui.navigation.SportMateNavigation
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var theme: ThemeUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_SportMateAndroid)
        super.onCreate(savedInstanceState)
        applySystemBars(DEFAULT_DARK_THEME)
        setContent {
            val preference by theme.preference.collectAsStateWithLifecycle(initialValue = ThemePreference.Loading)
            val darkTheme = preference.darkTheme
            LaunchedEffect(darkTheme) { applySystemBars(darkTheme) }
            SportMateTheme(darkTheme = darkTheme) { SportMateNavigation() }
        }
    }

    private fun applySystemBars(darkTheme: Boolean) {
        val style = if (darkTheme) SystemBarStyle.dark(Color.TRANSPARENT)
        else SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK)
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }
}
