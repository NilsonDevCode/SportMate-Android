package com.sportmate.android.core.components.events

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.TimeZone
import kotlin.time.Instant

private const val DATE_SKELETON = "EEE d MMM HHmm"
private const val PRIMARY_LOCALE_INDEX = 0
private const val PREVIEW_INSTANT = "2027-01-15T17:00:00Z"
private const val PREVIEW_END = "2027-01-15T18:00:00Z"
private const val PREVIEW_ZONE = "Europe/Madrid"

@Composable
fun EventDateLocation(
    startsAt: Instant,
    endsAt: Instant,
    zoneId: String,
    municipalityName: String,
    localityName: String,
    modifier: Modifier = Modifier,
) {
    val locale = LocalConfiguration.current.locales[PRIMARY_LOCALE_INDEX]
    val date = remember(startsAt, endsAt, zoneId, locale) {
        val formatter = SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, DATE_SKELETON), locale).apply {
            timeZone = TimeZone.getTimeZone(zoneId)
        }
        formatter.format(Date(startsAt.toEpochMilliseconds())) to formatter.format(Date(endsAt.toEpochMilliseconds()))
    }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs)),
    ) {
        Text(stringResource(R.string.event_schedule_range, date.first, date.second), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = if (municipalityName == localityName) municipalityName
            else stringResource(R.string.event_location_format, localityName, municipalityName),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EventDateLocationPreview() {
    SportMateTheme {
        EventDateLocation(
            startsAt = Instant.parse(PREVIEW_INSTANT),
            endsAt = Instant.parse(PREVIEW_END),
            zoneId = PREVIEW_ZONE,
            municipalityName = stringResource(R.string.event_preview_municipality),
            localityName = stringResource(R.string.event_preview_locality),
        )
    }
}
