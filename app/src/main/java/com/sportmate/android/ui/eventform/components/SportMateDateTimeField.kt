package com.sportmate.android.ui.eventform.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.MAINLAND_EVENT_ZONE
import com.sportmate.android.ui.eventform.datePickerMillis
import com.sportmate.android.ui.eventform.eventStartInstant
import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import kotlin.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SportMateDateTimeField(
    value: Instant?,
    onValueChange: (Instant?) -> Unit,
    modifier: Modifier = Modifier,
    zoneId: String = MAINLAND_EVENT_ZONE,
    enabled: Boolean = true,
    isEnd: Boolean = false,
) {
    val zone = remember(zoneId) { TimeZone.getTimeZone(zoneId) }
    var showDate by rememberSaveable(zoneId) { mutableStateOf(false) }
    var chosenDate by rememberSaveable(zoneId) { mutableStateOf<Long?>(null) }
    var invalidTime by rememberSaveable(zoneId) { mutableStateOf(false) }
    val display = value?.let {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).apply { timeZone = zone }.format(Date(it.toEpochMilliseconds()))
    }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
        Text(stringResource(if (isEnd) R.string.create_end_zone else R.string.create_start_zone, zone.id))
        if (value != null) Text(stringResource(R.string.create_zone_change_hint))
        OutlinedButton(onClick = { showDate = true; invalidTime = false }, modifier = Modifier.fillMaxWidth(), enabled = enabled) {
            Text(display ?: stringResource(if (isEnd) R.string.create_choose_end else R.string.create_choose_start))
        }
        if (value != null) TextButton(onClick = { onValueChange(null) }, enabled = enabled) { Text(stringResource(R.string.date_clear)) }
        if (invalidTime) Text(stringResource(R.string.create_invalid_local_time))
    }
    if (showDate && enabled) {
        val date = rememberDatePickerState(initialSelectedDateMillis = value?.let { datePickerMillis(it, zone) })
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = { chosenDate = date.selectedDateMillis; showDate = false }, enabled = date.selectedDateMillis != null) {
                    Text(stringResource(R.string.create_choose_time))
                }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text(stringResource(R.string.date_cancel)) } },
        ) { DatePicker(state = date) }
    }
    chosenDate?.takeIf { enabled }?.let { date ->
        val initial = remember(value, zone) { Calendar.getInstance(zone).apply { value?.let { timeInMillis = it.toEpochMilliseconds() } } }
        val time = rememberTimePickerState(initialHour = initial.get(Calendar.HOUR_OF_DAY), initialMinute = initial.get(Calendar.MINUTE), is24Hour = true)
        AlertDialog(
            onDismissRequest = { chosenDate = null },
            title = { Text(stringResource(R.string.create_choose_time)) },
            text = { TimePicker(state = time) },
            confirmButton = {
                TextButton(onClick = {
                    val instant = eventStartInstant(date, time.hour, time.minute, zone)
                    invalidTime = instant == null
                    if (instant != null) onValueChange(instant)
                    chosenDate = null
                }) { Text(stringResource(R.string.date_confirm)) }
            },
            dismissButton = { TextButton(onClick = { chosenDate = null }) { Text(stringResource(R.string.date_cancel)) } },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SportMateDateTimeFieldPreview() {
    SportMateTheme { SportMateDateTimeField(null, {}) }
}
