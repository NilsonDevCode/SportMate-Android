package com.sportmate.android.ui.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.sportmate.android.domain.model.SessionState
import com.sportmate.android.ui.login.LoginScreen
import com.sportmate.android.ui.register.RegisterScreen
import com.sportmate.android.ui.session.messages.messageRes
import com.sportmate.android.ui.welcome.WelcomeScreen

private const val ROOT_STACK_SIZE = 1

@Composable
fun UnauthenticatedNavigation(
    notice: SessionState.Notice?,
    onNoticeHandled: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val backStack = rememberNavBackStack(Destination.Welcome)

    LaunchedEffect(notice) {
        if (notice != null) {
            if (notice == SessionState.Notice.SIGN_IN_AGAIN ||
                notice == SessionState.Notice.PASSWORD_CHANGED ||
                notice == SessionState.Notice.ACCOUNT_CHANGE_UNCERTAIN
            ) {
                backStack.clear()
                backStack.add(Destination.Welcome)
                backStack.add(Destination.Login)
            }
            Toast.makeText(context, notice.messageRes(), Toast.LENGTH_LONG).show()
            onNoticeHandled()
        }
    }

    val navigateBack: () -> Unit = {
        if (backStack.size > ROOT_STACK_SIZE) backStack.removeLastOrNull()
    }
    val open: (Destination) -> Unit = { target ->
        if (backStack.lastOrNull() != target) {
            while (backStack.size > ROOT_STACK_SIZE) backStack.removeLastOrNull()
            backStack.add(target)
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
                    onNavigateToRegister = { open(Destination.Register) },
                    onNavigateToLogin = { open(Destination.Login) },
                )
            }
            entry<Destination.Register> {
                RegisterScreen(onNavigateToLogin = { open(Destination.Login) }, onBack = navigateBack)
            }
            entry<Destination.Login> {
                LoginScreen(onNavigateToRegister = { open(Destination.Register) }, onBack = navigateBack)
            }
        },
    )
}
