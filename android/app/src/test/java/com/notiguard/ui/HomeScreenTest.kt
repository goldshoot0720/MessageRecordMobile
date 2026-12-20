package com.notiguard.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.notiguard.ui.screens.HomeScreen
import com.notiguard.ui.theme.NotiGuardTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "w384dp-h832dp")
class HomeScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun switchingTabsWithoutAccessKeepsBlockingInactiveUntilGranted() {
        val granted = mutableStateOf(false)
        var settingsRequests = 0
        var toggles = 0
        compose.setContent {
            NotiGuardTheme {
                HomeScreen(
                    state = HomeUiState(masterEnabled = true),
                    accessGranted = granted.value,
                    iconFor = { null }, installedFor = { false },
                    onToggleMaster = { toggles++ },
                    onOpenSettings = { settingsRequests++ },
                    onOpenSearch = {}, onOpenApp = {}, onOpenRecord = {},
                    onOpenPopular = {}, onTimeRange = {},
                )
            }
        }
        val master = compose.onNodeWithContentDescription("啟用通知攔截")
        compose.onNodeWithText("應用程式").performClick().assertIsSelected()
        compose.onNodeWithText("常用應用程式").assertIsDisplayed()
        compose.onNodeWithText("通知紀錄").performClick().assertIsSelected()
        compose.onNodeWithText("還沒有通知紀錄").assertIsDisplayed()
        master.assertIsOff().assertIsNotEnabled()
        compose.onNodeWithText("需要授權").performClick()
        compose.runOnIdle {
            assertEquals(1, settingsRequests)
            granted.value = true
        }
        master.assertIsEnabled().assertIsOn()
        compose.runOnIdle { assertEquals(0, toggles) }
    }
}
