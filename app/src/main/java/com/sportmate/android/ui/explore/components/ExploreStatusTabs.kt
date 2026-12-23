package com.sportmate.android.ui.explore.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.EventStatus

@Composable
internal fun ExploreStatusTabs(
    status: EventStatus,
    enabled: Boolean,
    onStatus: (EventStatus) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s)),
    ) {
        FilterChip(
            selected = status == EventStatus.PUBLISHED,
            onClick = { onStatus(EventStatus.PUBLISHED) },
            label = { Text(stringResource(R.string.event_status_published)) },
            enabled = enabled,
        )
        FilterChip(
            selected = status == EventStatus.IN_PROGRESS,
            onClick = { onStatus(EventStatus.IN_PROGRESS) },
            label = { Text(stringResource(R.string.event_status_in_progress)) },
            enabled = enabled,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ExploreStatusTabsPreview() {
    SportMateTheme { ExploreStatusTabs(EventStatus.PUBLISHED, true, {}) }
}
