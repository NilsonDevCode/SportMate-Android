package com.sportmate.android.core.components.events

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme

private const val EMPTY_CAPACITY = 0
private const val NO_PLACES = 0L
private const val MIN_PROGRESS = 0f
private const val MAX_PROGRESS = 1f
private const val PREVIEW_CAPACITY = 20
private const val PREVIEW_OCCUPIED = 12L
private const val PREVIEW_AVAILABLE = 8L

@Composable
fun EventCapacityIndicator(
    capacity: Int,
    occupiedPlaces: Long,
    availablePlaces: Long,
    modifier: Modifier = Modifier,
) {
    val progress = if (capacity > EMPTY_CAPACITY) {
        (occupiedPlaces.toFloat() / capacity).coerceIn(MIN_PROGRESS, MAX_PROGRESS)
    } else MIN_PROGRESS
    val full = availablePlaces <= NO_PLACES
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs)),
    ) {
        Text(
            text = if (full) stringResource(R.string.event_no_places)
            else stringResource(R.string.event_available_places, availablePlaces, capacity),
            style = MaterialTheme.typography.labelMedium,
            color = if (full) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.primary,
        )
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.capacity_indicator_height)),
            color = if (full) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EventCapacityIndicatorPreview() {
    SportMateTheme {
        EventCapacityIndicator(PREVIEW_CAPACITY, PREVIEW_OCCUPIED, PREVIEW_AVAILABLE)
    }
}
