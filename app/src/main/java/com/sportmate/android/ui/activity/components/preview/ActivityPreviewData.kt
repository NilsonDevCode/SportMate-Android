package com.sportmate.android.ui.activity.components.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sportmate.android.R
import com.sportmate.android.domain.model.EventBo
import com.sportmate.android.domain.model.EventLocationBo
import com.sportmate.android.domain.model.EventOrganizerType
import com.sportmate.android.domain.model.EventRegistrationBo
import com.sportmate.android.domain.model.EventStatus
import com.sportmate.android.domain.model.RegistrationStatus
import com.sportmate.android.ui.activity.state.ActivityRegistrationRow
import kotlin.time.Instant

private const val PREVIEW_ID = "00000000-0000-0000-0000-000000000001"
private const val PREVIEW_REGISTRATION_ID = "00000000-0000-0000-0000-000000000002"
private const val PREVIEW_REFERENCE_ID = 1L
private const val PREVIEW_CAPACITY = 20
private const val PREVIEW_OCCUPIED = 12L
private const val PREVIEW_AVAILABLE = 8L
private const val PREVIEW_START = "2099-01-15T17:00:00Z"
private const val PREVIEW_END = "2099-01-15T18:00:00Z"
private const val PREVIEW_REGISTERED = "2026-12-21T12:00:00Z"
private const val PREVIEW_ZONE = "Europe/Madrid"
private const val PREVIEW_MAPS = "https://www.google.com/maps"

@Composable
internal fun activityPreviewEvent(): EventBo = EventBo(
    id = PREVIEW_ID,
    organizerType = EventOrganizerType.PRIVATE,
    organizerName = stringResource(R.string.event_preview_organizer),
    sportId = PREVIEW_REFERENCE_ID,
    municipalityId = PREVIEW_REFERENCE_ID,
    localityId = PREVIEW_REFERENCE_ID,
    location = EventLocationBo(stringResource(R.string.event_preview_municipality), stringResource(R.string.event_preview_locality), PREVIEW_ZONE),
    title = stringResource(R.string.event_preview_title),
    description = stringResource(R.string.event_preview_title),
    mapsUrl = PREVIEW_MAPS,
    capacity = PREVIEW_CAPACITY,
    occupiedPlaces = PREVIEW_OCCUPIED,
    availablePlaces = PREVIEW_AVAILABLE,
    startsAt = Instant.parse(PREVIEW_START),
    endsAt = Instant.parse(PREVIEW_END),
    status = EventStatus.PUBLISHED,
    revision = PREVIEW_REFERENCE_ID,
    organizerUserId = PREVIEW_REGISTRATION_ID,
)

@Composable
internal fun activityPreviewRegistration(): ActivityRegistrationRow = ActivityRegistrationRow(
    registration = EventRegistrationBo(PREVIEW_REGISTRATION_ID, PREVIEW_ID, RegistrationStatus.PENDING_RECONFIRMATION,
        Instant.parse(PREVIEW_REGISTERED), Instant.parse(PREVIEW_REGISTERED), reconfirmationRevision = PREVIEW_REFERENCE_ID),
    event = activityPreviewEvent(),
)
