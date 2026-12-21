package com.sportmate.android.ui.activity.manage.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme

private const val NO_INSET = 0

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ManageEventHeader(onBack: () -> Unit, enabled: Boolean, modifier: Modifier = Modifier) {
    TopAppBar(
        modifier = modifier,
        title = { Text(stringResource(R.string.activity_manage)) },
        navigationIcon = {
            IconButton(onClick = onBack, enabled = enabled) {
                Icon(painterResource(R.drawable.ic_nav_back), stringResource(R.string.nav_back))
            }
        },
        // The parent navigation scaffold already applies the system bars' insets.
        windowInsets = WindowInsets(NO_INSET, NO_INSET, NO_INSET, NO_INSET),
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

@Preview(showBackground = true)
@Composable
private fun ManageEventHeaderPreview() {
    SportMateTheme { ManageEventHeader({}, true) }
}
