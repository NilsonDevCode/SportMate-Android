package com.sportmate.android.ui.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportmate.android.domain.model.NetworkFailure
import com.sportmate.android.domain.model.NotificationPageBo
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.domain.usecase.DeleteNotificationUseCase
import com.sportmate.android.domain.usecase.DeleteReadNotificationsUseCase
import com.sportmate.android.domain.usecase.GetNotificationsUseCase
import com.sportmate.android.domain.usecase.MarkAllNotificationsReadUseCase
import com.sportmate.android.domain.usecase.MarkNotificationReadUseCase
import com.sportmate.android.domain.usecase.NOTIFICATION_PAGE_SIZE
import com.sportmate.android.domain.usecase.SessionUseCase
import com.sportmate.android.ui.notifications.state.NotificationAction
import com.sportmate.android.ui.notifications.state.NotificationLoadState
import com.sportmate.android.ui.notifications.state.NotificationRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onSubscription
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val REQUEST_BUFFER = 1
private const val NO_SUBSCRIBERS = 0
private const val NEXT_PAGE = 1
private const val NO_DELAY = 0L
private const val FOREGROUND_REFRESH_MILLIS = 60_000L

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val session: SessionUseCase,
    private val getNotifications: GetNotificationsUseCase,
    private val markRead: MarkNotificationReadUseCase,
    private val markAllRead: MarkAllNotificationsReadUseCase,
    private val deleteNotification: DeleteNotificationUseCase,
    private val deleteRead: DeleteReadNotificationsUseCase,
) : ViewModel() {
    private val snapshot = MutableStateFlow(NotificationsUiState())
    private val requests = MutableSharedFlow<NotificationRequest>(extraBufferCapacity = REQUEST_BUFFER)

    val uiState: StateFlow<NotificationsUiState> = combine(session.session, snapshot) { current, state ->
        val owner = (current as? SessionState.Authenticated)?.citizen?.id
        if (owner != null && owner == state.ownerId) state else NotificationsUiState()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, NotificationsUiState())

    init {
        viewModelScope.launch {
            session.session.map { (it as? SessionState.Authenticated)?.citizen?.id }
                .distinctUntilChanged().collectLatest { owner ->
                    snapshot.value = NotificationsUiState(ownerId = owner)
                    if (owner != null) observeRequests(owner)
                }
        }
    }

    fun onAction(action: NotificationAction) {
        val state = snapshot.value
        val owner = (session.session.value as? SessionState.Authenticated)?.citizen?.id ?: return
        if (state.ownerId != owner || requests.subscriptionCount.value == NO_SUBSCRIBERS || !canExecute(state, action)) return
        snapshot.value = state.copy(operation = action)
        if (!requests.tryEmit(NotificationRequest(owner, action))) snapshot.value = state
    }

    // Called only inside the RESUMED lifecycle block. The ViewModel owns the refresh policy.
    suspend fun syncWhileForeground(inboxVisible: Boolean) {
        onAction(NotificationAction.Refresh)
        if (inboxVisible) return
        while (true) {
            delay(FOREGROUND_REFRESH_MILLIS)
            onAction(NotificationAction.Refresh)
        }
    }

    private fun canExecute(state: NotificationsUiState, action: NotificationAction): Boolean = when (action) {
        is NotificationAction.SelectFilter -> state.canRefresh && state.filter != action.filter
        is NotificationAction.Delete -> state.canMutate && state.notifications.any { it.id == action.notificationId }
        NotificationAction.DeleteRead -> state.canMutate
        NotificationAction.Refresh -> state.canRefresh
        NotificationAction.LoadMore -> state.canLoadMore
        NotificationAction.MarkAllRead -> state.canMarkAll
        is NotificationAction.MarkRead -> state.canMutate &&
            state.notifications.any { it.id == action.notificationId && it.isUnread }
    }

    private suspend fun observeRequests(owner: String) {
        requests.onSubscription { execute(owner, NotificationAction.Refresh) }.collect { request ->
            if (request.ownerId == owner) execute(owner, request.action)
        }
    }

    private suspend fun execute(owner: String, action: NotificationAction) {
        snapshot.value = snapshot.value.copy(operation = action)
        try {
            when (action) {
                is NotificationAction.SelectFilter -> {
                    snapshot.value = NotificationsUiState(ownerId = owner, filter = action.filter, operation = action)
                    load(owner, append = false)
                }
                is NotificationAction.Delete -> {
                    deleteNotification(owner, action.notificationId)
                    load(owner, append = false)
                }
                NotificationAction.DeleteRead -> {
                    deleteRead(owner)
                    load(owner, append = false)
                }
                NotificationAction.Refresh -> load(owner, append = false)
                NotificationAction.LoadMore -> load(owner, append = true)
                is NotificationAction.MarkRead -> {
                    markRead(owner, action.notificationId)
                    load(owner, append = false)
                }
                NotificationAction.MarkAllRead -> {
                    markAllRead(owner)
                    load(owner, append = false)
                }
            }
        } catch (failure: NetworkFailure) {
            currentCoroutineContext().ensureActive()
            onFailure(failure)
        }
    }

    private suspend fun load(owner: String, append: Boolean) {
        val state = snapshot.value
        val page = if (append) getNotifications(owner, state.nextPage, filter = state.filter) else getNotifications(owner, filter = state.filter)
        currentCoroutineContext().ensureActive()
        publishPage(owner, page, append)
    }

    private fun publishPage(owner: String, page: NotificationPageBo, append: Boolean) {
        val previous = snapshot.value.notifications.takeIf { append }.orEmpty()
        // A newly fetched duplicate takes precedence over an older snapshot.
        val merged = (page.content + previous).distinctBy { it.id }
            .sortedByDescending { it.createdAt }
        snapshot.value = NotificationsUiState(
            ownerId = owner,
            filter = snapshot.value.filter,
            notifications = merged,
            unreadCount = page.unreadCount,
            nextPage = page.page + NEXT_PAGE,
            hasMore = page.hasMore(NOTIFICATION_PAGE_SIZE),
            loadState = if (merged.isEmpty()) NotificationLoadState.Empty else NotificationLoadState.Content,
        )
    }

    private suspend fun onFailure(failure: NetworkFailure) {
        val blocked = failure.retryAfterMillis > NO_DELAY
        snapshot.value = snapshot.value.copy(
            operation = null,
            unreadCount = null,
            loadState = NotificationLoadState.Failure(failure.kind, blocked),
        )
        if (blocked) {
            delay(failure.retryAfterMillis)
            snapshot.value = snapshot.value.copy(loadState = NotificationLoadState.Failure(failure.kind, false))
        }
    }
}
