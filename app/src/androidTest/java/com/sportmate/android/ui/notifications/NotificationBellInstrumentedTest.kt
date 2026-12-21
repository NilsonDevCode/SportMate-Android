package com.sportmate.android.ui.notifications

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sportmate.android.R
import com.sportmate.android.core.theme.SportMateTheme
import com.sportmate.android.ui.notifications.components.NotificationBell
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotificationBellInstrumentedTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun bellAnnouncesUnreadCountAndOpensInbox() {
        var clicks = 0
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val label = context.getString(R.string.notifications_count, 3L)
        composeRule.setContent { SportMateTheme { NotificationBell(3L, { clicks++ }) } }
        composeRule.onNodeWithContentDescription(label).performClick()
        composeRule.runOnIdle { assertEquals(1, clicks) }
    }

    @Test
    fun bellCannotNavigateDuringMutation() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val label = context.getString(R.string.notifications_count_unknown)
        composeRule.setContent { SportMateTheme { NotificationBell(null, {}, enabled = false) } }
        composeRule.onNodeWithContentDescription(label).assertIsNotEnabled()
    }
}
