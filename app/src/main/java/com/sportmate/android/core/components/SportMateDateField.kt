package com.sportmate.android.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import kotlin.time.Instant

private const val UTC_MIDNIGHT = "T00:00:00Z"
private const val DATE_LENGTH = 10
private const val FIELD_WEIGHT = 1f
private const val EMPTY_DATE = ""

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SportMateDateField(
    value: String,
    label: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCalendar by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs)),
        ) {
            OutlinedButton(
                onClick = { showCalendar = true },
                modifier = Modifier.weight(FIELD_WEIGHT),
            ) {
                Icon(painterResource(R.drawable.ic_date_calendar), contentDescription = null)
                Text(
                    text = value.ifEmpty { stringResource(R.string.date_select) },
                    modifier = Modifier.weight(FIELD_WEIGHT),
                )
            }
            if (value.isNotEmpty()) {
                TextButton(onClick = { onValueChange(EMPTY_DATE) }) {
                    Text(stringResource(R.string.date_clear))
                }
            }
        }
    }

    if (showCalendar) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = dateMillis(value),
        )
        DatePickerDialog(
            onDismissRequest = { showCalendar = false },
            confirmButton = {
                TextButton(
                    enabled = pickerState.selectedDateMillis != null,
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            onValueChange(Instant.fromEpochMilliseconds(millis).toString().take(DATE_LENGTH))
                        }
                        showCalendar = false
                    },
                ) { Text(stringResource(R.string.date_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showCalendar = false }) {
                    Text(stringResource(R.string.date_cancel))
                }
            },
        ) {
            DatePicker(state = pickerState, showModeToggle = false)
        }
    }
}

private fun dateMillis(value: String): Long? = try {
    Instant.parse(value + UTC_MIDNIGHT).toEpochMilliseconds()
} catch (_: IllegalArgumentException) {
    null
}

@Preview(showBackground = true)
@Composable
private fun SportMateDateFieldPreview() {
    SportMateTheme {
        SportMateDateField(EMPTY_DATE, stringResource(R.string.explore_from), {})
    }
}
