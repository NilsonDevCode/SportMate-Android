package com.sportmate.android.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.ui.session.SessionGateScreen
import com.sportmate.android.ui.session.SessionHomeScreen
import com.sportmate.android.ui.session.SessionViewModel

@Composable
fun SportMateNavigation(
    modifier: Modifier = Modifier,
    viewModel: SessionViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onResume() }

    // Different composition branches: the guest back stack is removed on sign-in.
    // Protected content is not composed while a session is unverified.
    when (val session = state.session) {
        is SessionState.Guest -> GuestNavigation(
            notice = session.notice, onNoticeHandled = viewModel::onNoticeHandled, modifier = modifier,
        )
        is SessionState.Authenticated -> SessionHomeScreen(
            firstName = session.citizen.firstName,
            isWorking = state.isWorking,
            onLogout = viewModel::onLogout,
            modifier = modifier,
        )
        SessionState.Restoring, is SessionState.Unavailable -> SessionGateScreen(
            uiState = state, onRetry = viewModel::onRetry, onLogout = viewModel::onLogout, modifier = modifier,
        )
    }
}
