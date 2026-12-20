package com.notiguard.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.notiguard.data.AppSummary
import com.notiguard.data.NotificationRecord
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
        val state = mutableStateOf(HomeUiState())
        compose.setContent {
            NotiGuardTheme {
                HomeScreen(
                    state = state.value,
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
        compose.runOnIdle {
            state.value = HomeUiState(
                records = (1L..40L).map {
                    NotificationRecord(it, "uid$it", "test.app", "Test", "通知 $it", "內容",
                        postedAt = 100L - it, blocked = true)
                },
                apps = (1..40).map { AppSummary("test.$it", "App $it", 1, 1, 100L, true) },
            )
        }
        val apps = compose.onNodeWithText("應用程式")
        val records = compose.onNodeWithText("通知紀錄")
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(14)
        compose.onNodeWithText("通知 13").assertIsDisplayed()
        apps.performClick()
        compose.onAllNodesWithContentDescription("攔截中")[0].assertIsDisplayed()
        compose.runOnIdle { granted.value = false }
        apps.assertIsSelected()
        master.assertIsOff().assertIsNotEnabled()
        compose.onNodeWithText("需要授權").assertIsDisplayed()
        compose.onNodeWithContentDescription("攔截中").assertDoesNotExist()
        compose.onNode(hasScrollToIndexAction() and hasAnyDescendant(hasText("常用應用程式")))
            .performScrollToIndex(22)
        compose.onNodeWithText("App 20").assertIsDisplayed()
        records.performClick()
        compose.onNodeWithText("通知 13").assertIsDisplayed()
        compose.onNodeWithText("通知 1").assertDoesNotExist()
        apps.performClick()
        compose.onNodeWithText("App 20").assertIsDisplayed()
        compose.onNodeWithText("App 1").assertDoesNotExist()
        compose.runOnIdle { assertEquals(0, toggles) }
    }
}
