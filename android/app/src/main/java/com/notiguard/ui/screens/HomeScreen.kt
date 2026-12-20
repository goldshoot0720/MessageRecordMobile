package com.notiguard.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.notiguard.data.AppSummary
import com.notiguard.data.NotificationRecord
import com.notiguard.data.TimeRange
import com.notiguard.ui.HomeUiState
import com.notiguard.ui.PopularApp
import com.notiguard.ui.PopularApps
import com.notiguard.ui.components.*
import com.notiguard.ui.theme.NG

private enum class Feed { RECORDS, APPS }

@Composable
fun HomeScreen(
    state: HomeUiState,
    accessGranted: Boolean,
    iconFor: (String) -> ImageBitmap?,
    installedFor: (String) -> Boolean,
    onToggleMaster: (Boolean) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenApp: (AppSummary) -> Unit,
    onOpenRecord: (NotificationRecord) -> Unit,
    onOpenPopular: (PopularApp) -> Unit,
    onOpenSettings: () -> Unit,
    onTimeRange: (TimeRange) -> Unit,
) {
    var feed by rememberSaveable { mutableStateOf(Feed.RECORDS) }
    var menuOpen by remember { mutableStateOf(false) }
    var showStats by rememberSaveable { mutableStateOf(false) }
    var popular by remember { mutableStateOf(emptyList<PopularApp>()) }
    LifecycleResumeEffect(Unit) {
        popular = PopularApps.ordered(installedFor)
        onPauseOrDispose { }
    }
    val recordsScroll = rememberLazyListState()
    val appsScroll = rememberLazyListState()
    if (showStats) StatsDialog(state) { showStats = false }

    BoxWithConstraints(Modifier.fillMaxSize().screenBackground().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        val scrollBrand = maxHeight < 440.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
        val brandBar: @Composable () -> Unit = {
            Row(Modifier.fillMaxWidth().padding(start = if (scrollBrand) 2.dp else 20.dp, end = 8.dp, top = 4.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Wordmark(Modifier.weight(1f))
                IconAction(GuardIcons.Search, "搜尋通知", onOpenSearch)
                Box {
                    IconAction(GuardIcons.More, "更多選項", { menuOpen = true })
                    DropdownMenu(menuOpen, { menuOpen = false }, containerColor = NG.card) {
                        DropdownMenuItem(text = { Text("通知統計") },
                            leadingIcon = { GuardIcon(GuardIcons.Chart, null, Modifier.size(18.dp)) },
                            onClick = { menuOpen = false; showStats = true })
                        DropdownMenuItem(text = { Text("通知存取設定") },
                            leadingIcon = { GuardIcon(GuardIcons.Settings, null, Modifier.size(18.dp)) },
                            onClick = { menuOpen = false; onOpenSettings() })
                    }
                }
            }
        }
        Column(Modifier.widthIn(max = 720.dp).fillMaxSize()) {
            if (!scrollBrand) brandBar()
            Row(Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                TabStrip(listOf(Feed.RECORDS to "通知紀錄", Feed.APPS to "應用程式"), feed, { feed = it }, Modifier.weight(1f))
                RangeMenu(state.timeRange, onTimeRange)
            }
            HorizontalDivider(color = NG.lineSoft)
            LazyColumn(
                state = if (feed == Feed.RECORDS) recordsScroll else appsScroll,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (scrollBrand) item(key = "brand") { brandBar() }
                item(key = "overview") {
                    Overview(state, accessGranted, onToggleMaster, onOpenSettings) { showStats = true }
                }
                if (feed == Feed.RECORDS) {
                    if (state.records.isEmpty()) {
                        item {
                            SectionHeading("最近通知")
                            EmptyMessage(GuardIcons.Message, "還沒有通知紀錄", when {
                                !accessGranted -> "開啟通知存取後，收到的通知就會出現在這裡。"
                                state.timeRange == TimeRange.ALL -> "下一則收到的通知會出現在這裡。"
                                else -> "這段時間沒有通知，可以選擇更長的時間範圍。"
                            })
                        }
                    } else {
                        datedRecords(state.records, iconFor, onOpenRecord)
                    }
                } else {
                    item(key = "popular") {
                        SectionHeading("常用應用程式")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            items(popular, key = { it.packageName }) { app ->
                                Column(
                                    Modifier.width(68.dp).clip(NG.rowShape).clickable { onOpenPopular(app) }
                                        .padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    AppGlyph(app.packageName, app.label, iconFor(app.packageName), size = 40)
                                    Text(app.label, style = NG.pill, color = NG.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (!installedFor(app.packageName)) Text("未安裝", style = NG.pill, color = NG.inkMuted)
                                }
                            }
                        }
                    }
                    item { SectionHeading("有紀錄的應用程式", "${state.apps.size} 個") }
                    if (state.apps.isEmpty()) {
                        item { EmptyMessage(GuardIcons.Apps, "目前沒有應用程式紀錄", "可先點選上方的應用程式設定攔截規則。") }
                    }
                    items(state.apps, key = { it.packageName }) { app ->
                        Row(
                            Modifier.fillMaxWidth().clip(NG.rowShape).background(NG.card)
                                .border(1.dp, NG.lineSoft, NG.rowShape).clickable { onOpenApp(app) }.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            AppGlyph(app.packageName, app.appLabel, iconFor(app.packageName))
                            Column(Modifier.weight(1f)) {
                                Text(app.appLabel, style = NG.appName, color = NG.ink)
                                Text("共 ${app.total} 則 · 已攔截 ${app.blockedCount} 則", style = NG.caption, color = NG.inkMuted)
                            }
                            if (accessGranted && state.masterEnabled && app.isBlocking)
                                GuardIcon(GuardIcons.Shield, "攔截中", Modifier.size(17.dp), NG.accent)
                            GuardIcon(GuardIcons.ChevronRight, null, Modifier.size(17.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Overview(
    state: HomeUiState,
    accessGranted: Boolean,
    onToggle: (Boolean) -> Unit,
    onSettings: () -> Unit,
    onStats: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().clip(NG.cardShape).background(NG.card).border(1.dp, NG.lineSoft, NG.cardShape)) {
        Row(
            Modifier.fillMaxWidth().archiveGrid().clickable(role = Role.Button, onClickLabel = "查看通知統計", onClick = onStats)
                .padding(start = 20.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("通知總數", style = NG.caption, color = Color.White)
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(state.stats.total.toString(), color = NG.citron, fontWeight = FontWeight.Bold,
                        fontSize = 43.sp, lineHeight = 50.sp, letterSpacing = (-1.5).sp)
                    Text("則", Modifier.padding(bottom = 6.dp), style = NG.caption, color = Color.White)
                }
                Text("已攔截 ${state.stats.blockedCount} · 已允許 ${state.stats.total - state.stats.blockedCount}",
                    style = NG.caption, color = Color.White)
            }
            ArchiveArt(Modifier.width(126.dp).height(106.dp))
        }
        Row(Modifier.padding(start = 16.dp, end = 12.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            GuardIcon(GuardIcons.Shield, null, Modifier.size(18.dp), NG.accent)
            Text("通知攔截", Modifier.weight(1f), style = NG.appName, color = NG.ink)
            if (!accessGranted) TextButton(onClick = onSettings) { Text("需要授權") }
            GuardSwitch(
                checked = accessGranted && state.masterEnabled,
                onCheckedChange = onToggle,
                contentDescription = "啟用通知攔截",
                enabled = accessGranted,
            )
        }
    }
}

@Composable
private fun StatsDialog(state: HomeUiState, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, containerColor = NG.card, shape = NG.cardShape,
        title = { Text("通知統計", style = NG.navTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(state.timeRange.label, style = NG.caption, color = NG.inkMuted)
                listOf("全部通知" to state.stats.total, "已攔截" to state.stats.blockedCount,
                    "已允許" to state.stats.total - state.stats.blockedCount, "應用程式" to state.stats.appCount,
                    "今日已攔截" to state.blockedToday).forEach { (label, value) ->
                    HorizontalDivider(color = NG.lineSoft)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(label, Modifier.weight(1f), style = NG.body, color = NG.ink)
                        Text(value.toString(), style = NG.statValue, color = NG.accent)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("完成") } },
    )
}
