package com.sportmate.android.ui.create.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateTextField
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.create.form.CreateEventForm

private const val DESCRIPTION_MIN_LINES = 4

@Composable
internal fun CreateEventFields(
    form: CreateEventForm,
    onChange: (CreateEventForm) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s))) {
        SportMateTextField(form.title, stringResource(R.string.create_title), { onChange(form.copy(title = it)) })
        OutlinedTextField(
            value = form.description,
            onValueChange = { onChange(form.copy(description = it)) },
            label = { Text(stringResource(R.string.create_description)) },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            minLines = DESCRIPTION_MIN_LINES,
        )
        SportMateTextField(form.mapsUrl, stringResource(R.string.create_maps), { onChange(form.copy(mapsUrl = it)) }, keyboardType = KeyboardType.Uri)
        Text(stringResource(R.string.create_maps_help), style = MaterialTheme.typography.bodySmall)
        SportMateTextField(form.capacity, stringResource(R.string.create_capacity), { onChange(form.copy(capacity = it)) }, keyboardType = KeyboardType.Number)
    }
}

@Preview(showBackground = true)
@Composable
private fun CreateEventFieldsPreview() {
    SportMateTheme { CreateEventFields(CreateEventForm(), {}) }
}
