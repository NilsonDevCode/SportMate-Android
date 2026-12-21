package com.sportmate.android.ui.activity.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.activity.state.ActivitySection

@Composable
internal fun ActivitySectionTabs(
    section: ActivitySection,
    onSection: (ActivitySection) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs)),
    ) {
        ActivitySection.entries.forEach { item ->
            FilterChip(selected = section == item, onClick = { onSection(item) }, label = { Text(stringResource(item.titleRes)) })
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ActivitySectionTabsPreview() {
    SportMateTheme { ActivitySectionTabs(ActivitySection.CREATED, {}) }
}
