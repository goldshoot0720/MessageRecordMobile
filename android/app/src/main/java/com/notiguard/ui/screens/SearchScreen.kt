package com.notiguard.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.notiguard.data.NotificationRecord
import com.notiguard.data.RecordFilter
import com.notiguard.data.TimeRange
import com.notiguard.ui.Fmt
import com.notiguard.ui.SearchResults
import com.notiguard.ui.components.*
import com.notiguard.ui.theme.NG

@Composable
fun SearchScreen(
    appLabel: String,
    query: String,
    filter: RecordFilter,
    timeRange: TimeRange,
    results: SearchResults,
    recent: List<String>,
    onQuery: (String) -> Unit,
    onFilter: (RecordFilter) -> Unit,
    onTimeRange: (TimeRange) -> Unit,
    onRetry: () -> Unit,
    onCommit: () -> Unit,
    onPickRecent: (String) -> Unit,
    onRemoveRecent: (String) -> Unit,
    onClearRecent: () -> Unit,
    onBack: () -> Unit,
    onOpenRecord: (NotificationRecord) -> Unit,
    iconFor: (String) -> ImageBitmap?,
) {
    var confirmClear by remember(query, recent) { mutableStateOf(false) }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("清除所有最近搜尋？") },
            text = { Text("將移除全部 ${recent.size} 筆搜尋詞，通知紀錄會保留。") },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("取消") }
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    onClearRecent()
                }) { Text("確認清除", color = MaterialTheme.colorScheme.error) }
            },
        )
    }

    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val requester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        requester.requestFocus()
        keyboard?.show()
    }
    DisposableEffect(Unit) { onDispose { onCommit() } }

    Box(Modifier.fillMaxSize().screenBackground().safeDrawingPadding().imePadding(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 720.dp).fillMaxSize()) {
            Row(Modifier.padding(start = 4.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                IconAction(GuardIcons.Back, "返回", onBack)
                OutlinedTextField(
                    value = query, onValueChange = onQuery, singleLine = true,
                    modifier = Modifier.weight(1f).focusRequester(requester),
                    placeholder = { Text(if (appLabel.isBlank()) "搜尋通知" else "搜尋 $appLabel 通知",
                        maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { GuardIcon(GuardIcons.Search, null, Modifier.size(19.dp), NG.accent) },
                    trailingIcon = { if (query.isNotEmpty()) IconAction(GuardIcons.Close, "清除搜尋", {
                        onCommit()
                        onQuery("")
                        requester.requestFocus()
                        keyboard?.show()
                    }) },
                    shape = NG.buttonShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NG.accent, unfocusedBorderColor = NG.lineSoft,
                        focusedContainerColor = NG.card, unfocusedContainerColor = NG.card,
                        focusedPlaceholderColor = NG.inkMuted, unfocusedPlaceholderColor = NG.inkMuted,
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onCommit(); focus.clearFocus() }),
                )
            }
            val resultsScroll = key(query, filter, timeRange) { rememberLazyListState() }
            LazyColumn(
                state = resultsScroll,
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                item(key = "filters") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RecordFilters(filter, onFilter, Modifier.weight(1f))
                        RangeMenu(timeRange, onTimeRange)
                    }
                    HorizontalDivider(color = NG.lineSoft)
                }
                when {
                    query.isBlank() && recent.isNotEmpty() -> {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("最近搜尋", Modifier.weight(1f), style = NG.sectionTitle, color = NG.ink)
                                TextButton(onClick = { confirmClear = true }) { Text("全部清除") }
                            }
                        }
                        items(recent, key = { "recent-$it" }) { term ->
                            Row(Modifier.fillMaxWidth().clip(NG.rowShape).background(NG.card)
                                .clickable {
                                    focus.clearFocus()
                                    onPickRecent(term)
                                }
                                .padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                GuardIcon(GuardIcons.Clock, null, Modifier.size(17.dp))
                                Text(term, Modifier.weight(1f).padding(horizontal = 12.dp), style = NG.appName, color = NG.ink,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                                IconAction(GuardIcons.Close, "移除「$term」", { onRemoveRecent(term) })
                            }
                        }
                    }
                    query.isBlank() -> item {
                        EmptyMessage(GuardIcons.Search, "搜尋已儲存的通知",
                            if (appLabel.isBlank()) "輸入應用程式名稱、通知標題或內容。" else "輸入通知標題或內容，搜尋 $appLabel 的紀錄。")
                    }
                    results.loading -> item {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                        Text("搜尋中…", Modifier.padding(12.dp), style = NG.caption, color = NG.inkMuted)
                    }
                    results.failed -> item {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            EmptyMessage(GuardIcons.Info, "無法讀取通知", "請再試一次。")
                            OutlinedButton(onClick = onRetry) { Text("重試") }
                        }
                    }
                    results.records.isEmpty() -> item {
                        EmptyMessage(GuardIcons.Filter, "找不到符合的通知", "試試其他關鍵字，或調整時間與攔截篩選。")
                    }
                    else -> {
                        item { SectionHeading("搜尋結果", "${results.records.size} 則") }
                        items(results.records, key = { it.id }) { record ->
                            NotificationRow(record, iconFor(record.packageName), Fmt.timestamp(record.postedAt).substringBeforeLast(':')) {
                                focus.clearFocus()
                                onOpenRecord(record)
                            }
                        }
                    }
                }
            }
        }
    }
}
