package com.sportmate.android.core.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.sportmate.android.domain.model.DEFAULT_DARK_THEME

@Composable
fun SportMateTheme(
    darkTheme: Boolean = DEFAULT_DARK_THEME,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) {
        sportMateDarkColors()
    } else {
        sportMateLightColors()
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SportMateTypography,
        shapes = sportMateShapes(),
    ) {
        CompositionLocalProvider(
            LocalContentColor provides colorScheme.onBackground,
            content = content,
        )
    }
}
