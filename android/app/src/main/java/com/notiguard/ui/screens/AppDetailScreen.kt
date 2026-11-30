package com.notiguard.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.notiguard.data.NotificationRecord
import com.notiguard.data.RecordFilter
import com.notiguard.data.TimeRange
import com.notiguard.ui.AppDetailUiState
import com.notiguard.ui.components.*
import com.notiguard.ui.theme.NG

@Composable
fun AppDetailScreen(
    state: AppDetailUiState,
    icon: ImageBitmap?,
    onBack: () -> Unit,
    onSetFilter: (RecordFilter) -> Unit,
    onSetTimeRange: (TimeRange) -> Unit,
    onOpenSearch: () -> Unit,
    onSetBlocking: (Boolean) -> Unit,
    onOpenRecord: (NotificationRecord) -> Unit,
    onExport: () -> Unit,
) {
    Box(Modifier.fillMaxSize().screenBackground().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 720.dp).fillMaxSize()) {
            Row(Modifier.padding(horizontal = 6.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconAction(GuardIcons.Back, "返回", onBack)
                Text("應用程式紀錄", Modifier.weight(1f), style = NG.navTitle, color = NG.ink)
                IconAction(GuardIcons.Search, "搜尋此應用程式通知", onOpenSearch)
                IconAction(GuardIcons.Export, "匯出紀錄（JSON）", onExport)
            }
            HorizontalDivider(color = NG.lineSoft)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "app") {
                    Column(Modifier.fillMaxWidth().background(NG.card, NG.cardShape).border(1.dp, NG.lineSoft, NG.cardShape)) {
                        Row(Modifier.padding(horizontal = 16.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AppGlyph(state.packageName, state.appLabel, icon, size = 46)
                            Column(Modifier.weight(1f)) {
                                Text(state.appLabel, style = NG.navTitle, color = NG.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("共 ${state.total} 則通知", style = NG.caption, color = NG.inkMuted)
                            }
                        }
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = NG.lineSoft)
                        Row(Modifier.padding(horizontal = 16.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("攔截此應用程式", Modifier.weight(1f), color = NG.ink, style = NG.appName)
                            GuardSwitch(state.blocking, onSetBlocking, "攔截此應用程式的通知")
                        }
                    }
                }
                item(key = "filters") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RecordFilters(state.filter, onSetFilter, Modifier.weight(1f))
                        RangeMenu(state.timeRange, onSetTimeRange)
                    }
                    HorizontalDivider(color = NG.lineSoft)
                }
                if (state.records.isEmpty()) {
                    item {
                        EmptyMessage(GuardIcons.Archive, when (state.filter) {
                            RecordFilter.ALL -> "尚無通知紀錄"
                            RecordFilter.BLOCKED -> "沒有已攔截的通知"
                            RecordFilter.ALLOWED -> "沒有已允許的通知"
                        }, if (state.filter != RecordFilter.ALL) "可切換到「全部」查看其他通知。"
                        else if (state.timeRange != TimeRange.ALL) "這段時間沒有通知，可以選擇更長的時間範圍。"
                        else "收到這個應用程式的通知後，紀錄會出現在這裡。")
                    }
                } else {
                    datedRecords(state.records, { icon }, onOpenRecord)
                }
            }
        }
    }
}
