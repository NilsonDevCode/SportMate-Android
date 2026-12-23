package com.sportmate.android.ui.eventdetail

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.domain.model.MapsUrlPolicy
import com.sportmate.android.ui.eventdetail.components.EventDetailContent
import com.sportmate.android.ui.eventdetail.participant.ParticipantSection
import com.sportmate.android.ui.eventdetail.participant.ParticipantViewModel

@Composable
fun EventDetailScreen(
    eventId: String,
    modifier: Modifier = Modifier,
    viewModel: EventDetailViewModel = hiltViewModel(),
    participantViewModel: ParticipantViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val participantState by participantViewModel.uiState.collectAsStateWithLifecycle()
    val isOrganizer = state.isOrganizer && state.event?.id == eventId
    BackHandler(enabled = state.action != null || participantState.isExpelling) { }
    val context = LocalContext.current
    LaunchedEffect(eventId) { viewModel.onEventChanged(eventId) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onRetry() }
    LaunchedEffect(eventId, isOrganizer) {
        if (isOrganizer) participantViewModel.open(eventId)
    }
    LaunchedEffect(eventId, participantState.eventId, participantState.needsEventRefresh, state.isWorking, state.isRetryBlocked) {
        if (participantState.eventId == eventId && participantState.needsEventRefresh &&
            !state.isWorking && !state.isRetryBlocked && viewModel.onParticipantsChanged()
        ) {
            participantViewModel.acknowledgeEventRefresh(eventId)
        }
    }
    EventDetailContent(
        state = state,
        onRetry = {
            viewModel.onRetry()
            if (isOrganizer) participantViewModel.refresh()
        },
        onRegister = viewModel::onRegister,
        onCancel = viewModel::onCancelRegistration,
        onReconfirm = viewModel::onReconfirm,
        onMaps = { url ->
            val uri = Uri.parse(url)
            if (MapsUrlPolicy.isValid(url)) {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(context, R.string.detail_maps_unavailable, Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(context, R.string.detail_maps_unavailable, Toast.LENGTH_SHORT).show()
            }
        },
        modifier = modifier,
        participants = { id ->
            if (participantState.eventId == id) ParticipantSection(
                state = participantState,
                onRefresh = {
                    participantViewModel.refresh()
                    viewModel.onRetry()
                },
                onPrevious = participantViewModel::previousPage,
                onNext = participantViewModel::nextPage,
                onExpel = participantViewModel::requestExpulsion,
                onDismiss = participantViewModel::dismissExpulsion,
                onConfirm = participantViewModel::confirmExpulsion,
            )
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun EventDetailScreenPreview() {
    SportMateTheme { EventDetailContent(EventDetailUiState(), {}, {}, {}, {}, {}) }
}
