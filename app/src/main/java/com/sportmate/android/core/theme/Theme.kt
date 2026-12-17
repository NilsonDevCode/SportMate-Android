package com.sportmate.android.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

private const val DEFAULT_DARK_THEME = true

@Composable
fun SportMateTheme(
    darkTheme: Boolean = DEFAULT_DARK_THEME,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) sportMateDarkColors() else sportMateLightColors(),
        typography = SportMateTypography,
        shapes = sportMateShapes(),
        content = content,
    )
}
