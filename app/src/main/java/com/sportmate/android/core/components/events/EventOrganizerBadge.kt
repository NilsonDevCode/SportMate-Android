package com.sportmate.android.core.components.events

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.EventOrganizerType

@Composable
fun EventOrganizerBadge(
    organizerType: EventOrganizerType,
    modifier: Modifier = Modifier,
) {
    val municipal = organizerType == EventOrganizerType.MUNICIPAL
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = if (municipal) MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (municipal) MaterialTheme.colorScheme.onSecondaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Text(
            text = stringResource(if (municipal) R.string.event_municipal else R.string.event_private),
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.spacing_xs),
                vertical = dimensionResource(R.dimen.spacing_xxs),
            ),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EventOrganizerBadgePreview() {
    SportMateTheme { EventOrganizerBadge(EventOrganizerType.MUNICIPAL) }
}
