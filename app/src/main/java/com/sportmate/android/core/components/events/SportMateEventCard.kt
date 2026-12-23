package com.sportmate.android.core.components.events

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventLocationBo
import com.sportmate.android.domain.model.EventOrganizerType
import com.sportmate.android.domain.model.EventStatus
import kotlin.time.Instant

private const val PREVIEW_ID = "00000000-0000-0000-0000-000000000001"
private const val PREVIEW_REFERENCE_ID = 1L
private const val PREVIEW_CAPACITY = 20
private const val PREVIEW_OCCUPIED = 12L
private const val PREVIEW_AVAILABLE = 8L
private const val PREVIEW_INSTANT = "2027-01-15T17:00:00Z"
private const val PREVIEW_END = "2027-01-15T18:00:00Z"
private const val PREVIEW_ZONE = "Europe/Madrid"
private const val PREVIEW_MAPS_URL = "https://www.google.com/maps"

@Composable
fun SportMateEventCard(
    event: EventBo,
    sportName: String?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Card(
        modifier = modifier.fillMaxWidth().then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
        ),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation)),
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.card_padding)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s)),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EventOrganizerBadge(event.organizerType)
                if (sportName != null) {
                    Text(sportName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
            Text(stringResource(when (event.status) {
                EventStatus.PUBLISHED -> R.string.event_status_published
                EventStatus.IN_PROGRESS -> R.string.event_status_in_progress
                EventStatus.COMPLETED -> R.string.event_status_completed
                EventStatus.CANCELLED -> R.string.event_status_cancelled
            }), style = MaterialTheme.typography.labelLarge)
            Text(event.title, style = MaterialTheme.typography.titleLarge)
            Text(event.organizerName, style = MaterialTheme.typography.bodyMedium)
            EventDateLocation(
                startsAt = event.startsAt,
                endsAt = event.endsAt,
                zoneId = event.location.zoneId,
                municipalityName = event.location.municipalityName,
                localityName = event.location.localityName,
            )
            EventCapacityIndicator(
                capacity = event.capacity,
                occupiedPlaces = event.occupiedPlaces,
                availablePlaces = event.availablePlaces,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SportMateEventCardPreview() {
    SportMateTheme {
        SportMateEventCard(
            event = EventBo(
                id = PREVIEW_ID,
                organizerType = EventOrganizerType.MUNICIPAL,
                organizerName = stringResource(R.string.event_preview_organizer),
                sportId = PREVIEW_REFERENCE_ID,
                municipalityId = PREVIEW_REFERENCE_ID,
                localityId = PREVIEW_REFERENCE_ID,
                location = EventLocationBo(
                    municipalityName = stringResource(R.string.event_preview_municipality),
                    localityName = stringResource(R.string.event_preview_locality),
                    zoneId = PREVIEW_ZONE,
                ),
                title = stringResource(R.string.event_preview_title),
                description = stringResource(R.string.event_preview_title),
                mapsUrl = PREVIEW_MAPS_URL,
                capacity = PREVIEW_CAPACITY,
                occupiedPlaces = PREVIEW_OCCUPIED,
                availablePlaces = PREVIEW_AVAILABLE,
                startsAt = Instant.parse(PREVIEW_INSTANT),
                endsAt = Instant.parse(PREVIEW_END),
                status = EventStatus.PUBLISHED,
                revision = PREVIEW_REFERENCE_ID,
                townHallId = PREVIEW_ID,
            ),
            sportName = stringResource(R.string.event_preview_sport),
        )
    }
}
