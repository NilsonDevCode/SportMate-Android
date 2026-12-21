package com.sportmate.android.ui.create.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateTextField
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.SportBo
import java.text.Normalizer
import java.util.Locale

private const val EMPTY_QUERY = ""
private val DIACRITICS = Regex("\\p{M}+")

@Composable
internal fun CreateEventSportDialog(
    sports: List<SportBo>,
    onSelect: (SportBo) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf(EMPTY_QUERY) }
    val normalized = query.normalizedSearch()
    val results = sports.filter { it.name.normalizedSearch().contains(normalized) || it.categoryName.normalizedSearch().contains(normalized) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.create_choose_sport)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s))) {
                SportMateTextField(query, stringResource(R.string.create_search_sport), { query = it })
                LazyColumn(modifier = Modifier.heightIn(max = dimensionResource(R.dimen.create_sport_list_height))) {
                    items(results, key = { it.id }) { sport ->
                        TextButton(onClick = { onSelect(sport) }, modifier = Modifier.fillMaxWidth()) { Text(sport.name) }
                    }
                }
                if (results.isEmpty()) Text(stringResource(R.string.create_no_sports))
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.date_cancel)) } },
    )
}

private fun String.normalizedSearch(): String = Normalizer.normalize(trim(), Normalizer.Form.NFD)
    .replace(DIACRITICS, EMPTY_QUERY).lowercase(Locale.ROOT)

@Preview(showBackground = true)
@Composable
private fun CreateEventSportDialogPreview() {
    SportMateTheme { CreateEventSportDialog(emptyList(), {}, {}) }
}
