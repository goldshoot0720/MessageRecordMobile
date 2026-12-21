package com.notiguard.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.notiguard.data.NotificationRecord
import com.notiguard.data.RecordFilter
import com.notiguard.data.TimeRange
import com.notiguard.ui.screens.SearchScreen
import com.notiguard.ui.theme.NotiGuardTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], qualifiers = "w384dp-h832dp")
class SearchScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun removingOneTermAndCancellingBulkClearPreservesRemainingTerms() {
        val recent = mutableStateOf(listOf("會議", "車票", "訂單"))
        var clears = 0
        compose.setContent {
            NotiGuardTheme {
                SearchScreen(
                    appLabel = "", query = "", filter = RecordFilter.ALL,
                    timeRange = TimeRange.ALL, recent = recent.value, results = SearchResults(),
                    onQuery = {}, onFilter = {}, onTimeRange = {}, onRetry = {}, onCommit = {},
                    onPickRecent = { error("移除搜尋詞時不應觸發搜尋") },
                    onRemoveRecent = { recent.value = recent.value - it },
                    onClearRecent = {
                        clears++
                        recent.value = emptyList()
                    },
                    onBack = {}, onOpenRecord = {}, iconFor = { null },
                )
            }
        }
        compose.onNodeWithContentDescription("移除「車票」").performClick()
        compose.onNodeWithText("車票").assertDoesNotExist()
        val clearAll = compose.onNodeWithText("全部清除")
        clearAll.performClick()
        compose.onNodeWithText("將移除全部 2 筆搜尋詞，通知紀錄會保留。").assertIsDisplayed()
        compose.onNodeWithText("取消").performClick()
        compose.onNodeWithText("會議").assertIsDisplayed()
        compose.onNodeWithText("訂單").assertIsDisplayed()
        compose.runOnIdle { assertEquals(0, clears) }
        clearAll.performClick()
        compose.onNodeWithText("確認清除").performClick()
        compose.onNodeWithText("搜尋已儲存的通知").assertIsDisplayed()
        compose.onNodeWithText("最近搜尋").assertDoesNotExist()
        compose.runOnIdle { assertEquals(1, clears) }
    }

    @Test fun editingScrolledSearchShowsNewestMatchAndKeepsFilter() {
        val query = mutableStateOf("")
        val filter = mutableStateOf(RecordFilter.ALL)
        val records = (1L..40L).map {
            NotificationRecord(it, "uid$it", "test.mail", "Mail", "會議 $it", "內容",
                postedAt = 100L - it, blocked = it % 2 == 1L)
        }
        var opened: Long? = null
        var committed = ""
        compose.setContent {
            NotiGuardTheme {
                SearchScreen(
                    appLabel = "", query = query.value, filter = filter.value,
                    timeRange = TimeRange.ALL, recent = listOf("會"),
                    results = SearchResults(records.filter {
                        it.title.contains(query.value) && (filter.value == RecordFilter.ALL || it.blocked)
                    }),
                    onQuery = { query.value = it }, onFilter = { filter.value = it },
                    onTimeRange = {}, onRetry = {}, onCommit = { committed = query.value },
                    onPickRecent = { query.value = it }, onRemoveRecent = {}, onClearRecent = {},
                    onBack = {}, onOpenRecord = { opened = it.id }, iconFor = { null },
                )
            }
        }
        val field = compose.onNode(hasSetTextAction())
        field.assertIsFocused()
        compose.onNodeWithText("會").performClick()
        field.assertIsNotFocused()
        compose.onNodeWithText("已攔截").performClick()
        compose.onNodeWithText("20 則").assertIsDisplayed()
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(14)
        compose.onNodeWithText("會議 1").assertDoesNotExist()
        field.performClick()
        field.performTextReplacement("會議")
        compose.onNodeWithText("會議 1").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(1L, opened) }
        field.performClick().performImeAction()
        field.assertIsNotFocused()
        compose.runOnIdle { assertEquals("會議", committed) }
        compose.onNodeWithContentDescription("清除搜尋").performClick()
        field.assertIsFocused()
        compose.onNodeWithText("最近搜尋").assertIsDisplayed()
        compose.onNodeWithText("已攔截").assertIsSelected()
    }
}
