package com.sportmate.android.ui.eventdetail.participant

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.eventdetail.participant.components.ParticipantContent

@Composable
internal fun ParticipantSection(
    state: ParticipantUiState,
    onRefresh: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onExpel: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    ParticipantContent(state, onRefresh, onPrevious, onNext, onExpel, onDismiss, onConfirm)
}

@Preview(showBackground = true)
@Composable
private fun ParticipantSectionPreview() {
    SportMateTheme { ParticipantSection(ParticipantUiState(), {}, {}, {}, {}, {}, {}) }
}
