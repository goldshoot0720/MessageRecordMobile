package com.notiguard.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.notiguard.R
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notiguard.ui.components.*
import com.notiguard.ui.theme.NG

@Composable
fun PermissionScreen(onOpenSettings: () -> Unit, onSkip: () -> Unit) {
    Box(Modifier.fillMaxSize().screenBackground().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 560.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Wordmark(Modifier.weight(1f))
                TextButton(onClick = onSkip) { Text("稍後設定", color = NG.inkMuted) }
            }
            Spacer(Modifier.height(18.dp))
            Box(Modifier.fillMaxWidth().heightIn(max = 214.dp).aspectRatio(1.85f).clip(NG.cardShape).archiveGrid(),
                contentAlignment = Alignment.Center) {
                ArchiveArt(Modifier.fillMaxHeight(0.94f).aspectRatio(1.30f))
            }
            Spacer(Modifier.height(24.dp))
            Text("開啟通知存取", color = NG.ink, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 40.sp)
            Spacer(Modifier.height(7.dp))
            Text("授權後即可保存通知，並選擇要攔截的應用程式。所有紀錄只儲存在這台裝置上。",
                style = NG.body, color = NG.inkMuted)
            Spacer(Modifier.height(20.dp))
            HorizontalDivider(color = NG.lineSoft)
            Step("1", "前往系統的通知存取設定")
            HorizontalDivider(color = NG.lineSoft)
            Step("2", "找到「${stringResource(R.string.app_name)}」，開啟並允許通知存取")
            HorizontalDivider(color = NG.lineSoft)
            Spacer(Modifier.height(22.dp))
            Button(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = NG.buttonShape) {
                Text("前往系統設定", style = NG.appName)
                Spacer(Modifier.width(10.dp))
                GuardIcon(GuardIcons.Arrow, null, Modifier.size(19.dp), MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

@Composable
private fun Step(number: String, label: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(26.dp).background(NG.accentSoft, CircleShape), contentAlignment = Alignment.Center) {
            Text(number, fontFamily = FontFamily.Monospace, style = NG.pill, color = NG.accent)
        }
        Text(label, style = NG.summary, color = NG.ink)
    }
}
