package com.sportmate.android.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.sportmate.android.domain.model.CitizenBo
import com.sportmate.android.ui.activity.ActivityScreen
import com.sportmate.android.ui.create.CreateEventScreen
import com.sportmate.android.ui.explore.ExploreScreen
import com.sportmate.android.ui.home.HomeScreen
import com.sportmate.android.ui.navigation.components.SportMateBottomBar
import com.sportmate.android.ui.navigation.components.SportMateNavigationHeader
import com.sportmate.android.ui.notifications.NotificationsScreen
import com.sportmate.android.ui.profile.ProfileScreen

private const val ROOT_STACK_SIZE = 1

@Composable
fun AuthenticatedNavigation(
    citizen: CitizenBo,
    isWorking: Boolean,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(Destination.Home)
    val current = backStack.lastOrNull() as? Destination ?: Destination.Home
    val navigateBack: () -> Unit = {
        if (backStack.size > ROOT_STACK_SIZE) backStack.removeLastOrNull()
    }
    val openTab: (Destination) -> Unit = { target ->
        if (current != target) {
            while (backStack.size > ROOT_STACK_SIZE) backStack.removeLastOrNull()
            if (target != Destination.Home) backStack.add(target)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SportMateNavigationHeader(
                destination = current,
                onNotifications = {
                    if (current != Destination.Notifications) {
                        backStack.add(Destination.Notifications)
                    }
                },
                onBack = navigateBack,
            )
        },
        bottomBar = {
            if (current != Destination.Notifications) {
                SportMateBottomBar(selected = current, onSelect = openTab)
            }
        },
    ) { padding ->
        NavDisplay(
            backStack = backStack,
            modifier = Modifier.fillMaxSize().padding(padding),
            onBack = navigateBack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entry<Destination.Home> {
                    HomeScreen(citizen = citizen, onExplore = { openTab(Destination.Explore) })
                }
                entry<Destination.Explore> { ExploreScreen() }
                entry<Destination.CreateEvent> { CreateEventScreen() }
                entry<Destination.Activity> { ActivityScreen() }
                entry<Destination.Profile> {
                    ProfileScreen(
                        firstName = citizen.firstName,
                        isWorking = isWorking,
                        onLogout = onLogout,
                    )
                }
                entry<Destination.Notifications> { NotificationsScreen() }
            },
        )
    }
}
