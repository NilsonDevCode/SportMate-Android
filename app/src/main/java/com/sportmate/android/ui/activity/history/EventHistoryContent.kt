package com.sportmate.android.ui.activity.history

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateFormError
import com.sportmate.android.core.components.SportMateLoading
import com.sportmate.android.core.components.events.SportMateEventCard
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.EventHistoryMutation
import com.sportmate.android.domain.model.EventHistoryScope
import com.sportmate.android.ui.session.messages.messageRes

@Composable
internal fun EventHistoryContent(
    state: EventHistoryUiState,
    onEvent: (String) -> Unit,
    onRefresh: () -> Unit,
    onMore: () -> Unit,
    onFilter: (EventHistoryScope) -> Unit,
    onToggle: (String) -> Unit,
    onRequest: (EventHistoryMutation) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val enabled = !state.loading && !state.working
    val canDelete = enabled && !state.uncertain
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s))) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            EventHistoryScope.entries.forEach { scope ->
                FilterChip(selected = state.scope == scope, onClick = { onFilter(scope) }, enabled = enabled,
                    label = { Text(stringResource(historyScopeRes(scope))) })
            }
        }
        Text(stringResource(R.string.history_total, state.total))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            TextButton(onClick = onRefresh, enabled = enabled) { Text(stringResource(R.string.activity_refresh)) }
            TextButton(onClick = { onRequest(EventHistoryMutation.DeleteMultiple(state.selected)) }, enabled = canDelete && state.selected.isNotEmpty()) {
                Text(stringResource(R.string.history_delete_selected, state.selected.size))
            }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            EventHistoryScope.entries.forEach { scope ->
                TextButton(onClick = { onRequest(EventHistoryMutation.Clear(scope)) }, enabled = canDelete) {
                    Text(stringResource(R.string.history_clear_scope, stringResource(historyScopeRes(scope))))
                }
            }
        }
        state.error?.let { SportMateFormError(it.messageRes()) }
        if (state.uncertain) Text(stringResource(R.string.history_uncertain))
        if (state.loading || state.working) SportMateLoading(stringResource(R.string.auth_loading))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s))) {
            items(state.events, key = { it.id }) { event ->
                EventHistoryRow(event, event.id in state.selected, canDelete, onEvent, onToggle, onRequest)
            }
            if (state.hasMore) item { TextButton(onClick = onMore, enabled = enabled) { Text(stringResource(R.string.home_load_more)) } }
            if (state.events.isEmpty() && enabled && state.error == null) item { Text(stringResource(R.string.activity_empty)) }
        }
    }
    state.confirmation?.let { EventHistoryConfirmation(it, onDismiss, onConfirm) }
}

@Preview(showBackground = true)
@Composable
private fun EventHistoryContentPreview() {
    SportMateTheme { EventHistoryContent(EventHistoryUiState(), {}, {}, {}, {}, {}, {}, {}, {}) }
}

internal fun historyScopeRes(scope: EventHistoryScope): Int = when (scope) {
    EventHistoryScope.ALL -> R.string.history_all
    EventHistoryScope.COMPLETED -> R.string.history_completed
    EventHistoryScope.CANCELLED -> R.string.history_cancelled
}
