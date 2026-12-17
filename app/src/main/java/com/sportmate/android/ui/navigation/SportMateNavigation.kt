package com.sportmate.android.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.sportmate.android.R
import com.sportmate.android.ui.welcome.WelcomeScreen

private const val ROOT_STACK_SIZE = 1

@Composable
fun SportMateNavigation(
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(Destination.Welcome)

    val navigateBack: () -> Unit = {
        if (backStack.size > ROOT_STACK_SIZE) {
            backStack.removeLastOrNull()
        }
    }

    NavDisplay(
        backStack = backStack,
        modifier = modifier.fillMaxSize(),
        onBack = navigateBack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<Destination.Welcome> {
                WelcomeScreen(
                    onNavigateToRegister = {
                        if (backStack.lastOrNull() == Destination.Welcome) {
                            backStack.add(Destination.Register)
                        }
                    },
                    onNavigateToLogin = {
                        if (backStack.lastOrNull() == Destination.Welcome) {
                            backStack.add(Destination.Login)
                        }
                    },
                )
            }

            entry<Destination.Register> {
                NavigationPlaceholder(
                    titleResId = R.string.navigation_register_title,
                    onBackClick = navigateBack,
                )
            }

            entry<Destination.Login> {
                NavigationPlaceholder(
                    titleResId = R.string.welcome_login,
                    onBackClick = navigateBack,
                )
            }
        },
    )
}
