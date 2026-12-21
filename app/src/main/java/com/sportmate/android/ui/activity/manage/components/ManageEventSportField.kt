package com.sportmate.android.ui.activity.manage.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.SportBo
import com.sportmate.android.ui.create.components.CreateEventSportDialog

@Composable
internal fun ManageEventSportField(
    selected: SportBo?,
    sports: List<SportBo>,
    onSelect: (SportBo) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    OutlinedButton(onClick = { showPicker = true }, enabled = sports.isNotEmpty(), modifier = modifier.fillMaxWidth()) {
        Text(selected?.name ?: stringResource(R.string.manage_keep_sport))
    }
    if (showPicker) CreateEventSportDialog(sports, { onSelect(it); showPicker = false }, { showPicker = false })
}

@Preview(showBackground = true)
@Composable
private fun ManageEventSportFieldPreview() {
    SportMateTheme { ManageEventSportField(null, emptyList(), {}) }
}
