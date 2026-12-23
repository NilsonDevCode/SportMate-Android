package com.sportmate.android.ui.activity.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sportmate.android.R
import com.sportmate.android.core.components.SportMateSecondaryButton
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.activity.ActivityUiState
import com.sportmate.android.ui.activity.history.EventHistoryScreen
import com.sportmate.android.ui.activity.state.ActivitySection

private const val OWN_KEY = "own:"
private const val REGISTRATION_KEY = "registration:"

@Composable
internal fun ActivityContent(
    uiState: ActivityUiState,
    onSection: (ActivitySection) -> Unit,
    onRefresh: () -> Unit,
    onMoreOwn: () -> Unit,
    onMoreRegistrations: () -> Unit,
    onEvent: (String) -> Unit,
    onManage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(dimensionResource(R.dimen.screen_horizontal_padding)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_s)),
    ) {
        ActivitySectionTabs(uiState.section, onSection)
        if (uiState.section == ActivitySection.OWN_HISTORY) {
            EventHistoryScreen(onEvent)
            return@Column
        }
        SportMateSecondaryButton(stringResource(R.string.activity_refresh), onRefresh,
            enabled = !uiState.isRetryBlocked && !uiState.own.isLoading && !uiState.registrations.isLoading &&
                !uiState.own.isLoadingMore && !uiState.registrations.isLoadingMore, modifier = Modifier.fillMaxWidth())
        if (uiState.isRetryBlocked) Text(stringResource(R.string.create_retry_blocked))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_m))) {
            if (uiState.section == ActivitySection.CREATED) {
                items(uiState.own.items, key = { OWN_KEY + it.id }) { event ->
                    ActivityOwnEventCard(event, uiState.sports[event.sportId]?.name,
                        uiState.section == ActivitySection.CREATED, onEvent, onManage)
                }
                item { ActivityPageFooter(uiState.own, uiState.isRetryBlocked, onRefresh, onMoreOwn) }
            }
            if (uiState.section != ActivitySection.CREATED) {
                if (uiState.section == ActivitySection.HISTORY) item {
                    Text(stringResource(R.string.activity_registered), style = MaterialTheme.typography.titleLarge)
                }
                items(uiState.registrations.items, key = { REGISTRATION_KEY + it.registration.id }) { row ->
                    ActivityRegistrationCard(row, row.event?.let { uiState.sports[it.sportId]?.name }, onEvent)
                }
                item { ActivityPageFooter(uiState.registrations, uiState.isRetryBlocked, onRefresh, onMoreRegistrations) }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ActivityContentPreview() {
    SportMateTheme { ActivityContent(ActivityUiState(), {}, {}, {}, {}, {}, {}) }
}
