package com.sportmate.android.ui.create

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.navigation.components.PendingDestinationContent

@Composable
fun CreateEventScreen(modifier: Modifier = Modifier) {
    PendingDestinationContent(modifier = modifier)
}

@Preview(showBackground = true)
@Composable
private fun CreateEventScreenPreview() {
    SportMateTheme { CreateEventScreen() }
}
