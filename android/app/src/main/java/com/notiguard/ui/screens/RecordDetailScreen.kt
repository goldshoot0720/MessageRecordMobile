package com.notiguard.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import com.notiguard.data.NotificationRecord
import com.notiguard.data.RecordSource
import com.notiguard.ui.Fmt
import com.notiguard.ui.components.*
import com.notiguard.ui.theme.NG

@Composable
fun RecordDetailScreen(
    record: NotificationRecord?,
    blocking: Boolean,
    icon: ImageBitmap?,
    onBack: () -> Unit,
    onAllowApp: () -> Unit,
    onBlockApp: () -> Unit,
    onForgetApp: () -> Unit,
) {
    var confirmRemoval by rememberSaveable { mutableStateOf(false) }
    if (confirmRemoval && record != null) {
        AlertDialog(
            onDismissRequest = { confirmRemoval = false }, containerColor = NG.card,
            title = { Text("移除 ${record.appLabel} 的紀錄？") },
            text = { Text("將刪除此應用程式的全部通知紀錄及攔截規則。此動作無法復原。") },
            confirmButton = { TextButton(onClick = { confirmRemoval = false; onForgetApp() }) { Text("移除", color = NG.danger) } },
            dismissButton = { TextButton(onClick = { confirmRemoval = false }) { Text("取消") } },
        )
    }
    Box(Modifier.fillMaxSize().screenBackground().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 720.dp).fillMaxSize()) {
            Row(Modifier.padding(horizontal = 6.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconAction(GuardIcons.Back, "返回", onBack)
                Text("通知詳情", style = NG.navTitle, color = NG.ink)
            }
            HorizontalDivider(color = NG.lineSoft)
            if (record == null) {
                EmptyMessage(GuardIcons.Archive, "找不到這筆紀錄", "請返回清單查看其他通知。")
                return@Column
            }
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp)) {
                Column(Modifier.fillMaxWidth().background(NG.card, NG.cardShape)
                    .border(1.dp, NG.lineSoft, NG.cardShape).padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppGlyph(record.packageName, record.appLabel, icon, size = 38)
                        Column(Modifier.weight(1f)) {
                            Text(record.appLabel, style = NG.appName, color = NG.ink)
                            Text(Fmt.daySub(record.postedAt) + " · " + Fmt.time(record.postedAt), style = NG.caption, color = NG.inkMuted)
                        }
                        StatusPill(record.blocked, expanded = true)
                    }
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = NG.lineSoft)
                    Spacer(Modifier.height(14.dp))
                    if (record.title.isNotBlank()) Text(record.title, style = NG.navTitle, color = NG.ink)
                    if (record.text.isNotBlank() && record.text != record.title) {
                        if (record.title.isNotBlank()) Spacer(Modifier.height(8.dp))
                        Text(record.text, style = NG.body, color = NG.ink)
                    }
                    if (record.title.isBlank() && record.text.isBlank()) Text("這則通知沒有文字內容", style = NG.body, color = NG.inkMuted)
                }
                Spacer(Modifier.height(12.dp))
                SectionHeading("紀錄資訊")
                MetaRow("通知時間", Fmt.timestamp(record.postedAt))
                MetaRow("通知類型", record.category ?: "未分類")
                if (record.removedAt != null) MetaRow("來源撤回時間", Fmt.timestamp(record.removedAt))
                MetaRow("紀錄來源", when (record.source) {
                    RecordSource.ANDROID_LISTENER -> "本機通知監聽"
                    RecordSource.COMPANION_SYNC -> "配對裝置同步"
                    RecordSource.SEED -> "示範資料"
                    else -> record.source
                })
                Spacer(Modifier.height(12.dp))
                SectionHeading("應用程式設定")
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("攔截此應用程式", style = NG.appName, color = NG.ink)
                        Text("之後收到的通知會移出通知欄並保留紀錄。", style = NG.caption, color = NG.inkMuted)
                    }
                    GuardSwitch(blocking, { if (it) onBlockApp() else onAllowApp() }, "攔截此應用程式的通知")
                }
                Spacer(Modifier.height(12.dp))
                TextButton(onClick = { confirmRemoval = true }) {
                    GuardIcon(GuardIcons.Trash, null, Modifier.size(16.dp), NG.danger)
                    Spacer(Modifier.width(7.dp))
                    Text("移除此應用程式的所有紀錄", color = NG.danger)
                }
            }
        }
    }
}

@Composable
private fun MetaRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, Modifier.weight(0.38f), style = NG.summary, color = NG.inkMuted)
        Text(value, Modifier.weight(0.62f), style = NG.summary, color = NG.ink)
    }
    HorizontalDivider(color = NG.lineSoft)
}
