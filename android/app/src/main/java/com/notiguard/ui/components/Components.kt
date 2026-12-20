package com.notiguard.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notiguard.R
import com.notiguard.data.NotificationRecord
import com.notiguard.data.RecordFilter
import com.notiguard.data.TimeRange
import com.notiguard.ui.Fmt
import com.notiguard.ui.theme.NG

/**
 * 常見 App 的品牌色與縮寫。示範資料裡的 App 沒安裝時也能顯示得出來，
 * 真的裝了就用系統圖示（見 [AppGlyph]）。
 */
object Brand {
    private val TABLE = mapOf(
        "jp.naver.line.android" to (Color(0xFF06C755) to "LINE"),
        "com.google.android.youtube" to (Color(0xFFFF0000) to "YT"),
        "com.instagram.android" to (Color(0xFFD62976) to "IG"),
        "com.facebook.katana" to (Color(0xFF1877F2) to "f"),
        "com.google.android.gm" to (Color(0xFFEA4335) to "M"),
        "com.android.chrome" to (Color(0xFF4285F4) to "C"),
        "com.shopee.tw" to (Color(0xFFEE4D2D) to "蝦"),
        "com.dcard.mobile" to (Color(0xFF0A6CA8) to "D"),
        "com.android.systemui" to (Color(0xFF33445C) to "系"),
        "com.whatsapp" to (Color(0xFF25D366) to "WA"),
        "org.telegram.messenger" to (Color(0xFF2AABEE) to "TG"),
        "com.facebook.orca" to (Color(0xFF0084FF) to "M"),
        "com.tencent.mm" to (Color(0xFF07C160) to "微"),
        "com.instagram.barcelona" to (Color(0xFF111111) to "@"),
        "com.Slack" to (Color(0xFF4A154B) to "S"),
        "com.discord" to (Color(0xFF5865F2) to "DC"),
    )

    fun color(packageName: String): Color =
        TABLE[packageName]?.first ?: fallbackColor(packageName)

    fun short(packageName: String, appLabel: String): String =
        TABLE[packageName]?.second ?: appLabel.take(2).ifBlank { "?" }

    /** 沒登記的 App 用 package name 的雜湊挑一個穩定的藍灰色調。 */
    private fun fallbackColor(packageName: String): Color {
        val palette = listOf(
            Color(0xFF3E5C82), Color(0xFF4A6B8A), Color(0xFF2F4A6B),
            Color(0xFF56708F), Color(0xFF34506E),
        )
        return palette[(packageName.hashCode().and(Int.MAX_VALUE)) % palette.size]
    }
}

/** App 圖示。有系統圖示就用系統的，沒有就退回品牌色字塊。 */
@Composable
fun AppGlyph(
    packageName: String,
    appLabel: String,
    icon: ImageBitmap?,
    modifier: Modifier = Modifier,
    size: Int = 40,
) {
    val shape = if (size >= 40) NG.iconShape else NG.iconShapeSmall
    if (icon != null) {
        Image(
            bitmap = icon,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.size(size.dp).clip(shape),
        )
        return
    }
    val color = Brand.color(packageName)
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(shape)
            .background(if (packageName == "com.google.android.gm" || packageName == "com.android.chrome") Color.White else color),
        contentAlignment = Alignment.Center,
    ) {
        if (packageName == "jp.naver.line.android") {
            Canvas(Modifier.size((size * 0.82f).dp)) {
                drawOval(Color.White, topLeft = Offset(0f, this.size.height * 0.06f),
                    size = Size(this.size.width, this.size.height * 0.78f))
                drawPath(Path().apply {
                    moveTo(this@Canvas.size.width * 0.44f, this@Canvas.size.height * 0.72f)
                    lineTo(this@Canvas.size.width * 0.40f, this@Canvas.size.height * 0.98f)
                    lineTo(this@Canvas.size.width * 0.75f, this@Canvas.size.height * 0.70f)
                    close()
                }, Color.White)
            }
            Text("LINE", color = color, fontSize = (size * 0.22f).sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.offset(y = (-size * 0.04f).dp))
        } else if (packageName == "com.google.android.youtube") {
            Canvas(Modifier.size((size * 0.70f).dp)) {
                drawRoundRect(Color.White, cornerRadius = androidx.compose.ui.geometry.CornerRadius(this.size.width * 0.18f),
                    topLeft = Offset(0f, this.size.height * 0.14f), size = Size(this.size.width, this.size.height * 0.72f))
                drawPath(Path().apply {
                    moveTo(this@Canvas.size.width * 0.40f, this@Canvas.size.height * 0.32f)
                    lineTo(this@Canvas.size.width * 0.70f, this@Canvas.size.height * 0.50f)
                    lineTo(this@Canvas.size.width * 0.40f, this@Canvas.size.height * 0.68f)
                    close()
                }, color)
            }
        } else if (packageName == "com.instagram.android") {
            Canvas(Modifier.size((size * 0.68f).dp)) {
                val stroke = Stroke(this.size.width * 0.08f)
                drawRoundRect(Color.White, cornerRadius = androidx.compose.ui.geometry.CornerRadius(this.size.width * 0.26f), style = stroke)
                drawCircle(Color.White, radius = this.size.width * 0.23f, style = stroke)
                drawCircle(Color.White, radius = this.size.width * 0.055f,
                    center = Offset(this.size.width * 0.77f, this.size.height * 0.23f))
            }
        } else if (packageName == "com.android.chrome") {
            Canvas(Modifier.size((size * 0.90f).dp)) {
                val diameter = this.size.width
                drawCircle(Color.White)
                val inset = diameter * 0.04f
                val bounds = Size(diameter - inset * 2, diameter - inset * 2)
                drawArc(Color(0xFFEA4335), 210f, 120f, true, Offset(inset, inset), bounds)
                drawArc(Color(0xFFFBBC05), 330f, 120f, true, Offset(inset, inset), bounds)
                drawArc(Color(0xFF34A853), 90f, 120f, true, Offset(inset, inset), bounds)
                drawCircle(Color.White, radius = diameter * 0.23f)
                drawCircle(Color(0xFF4285F4), radius = diameter * 0.18f)
            }
        } else if (packageName == "com.google.android.gm") {
            Canvas(Modifier.size((size * 0.72f).dp)) {
                val w = this.size.width
                val h = this.size.height
                val stroke = w * 0.14f
                drawLine(Color(0xFF4285F4), Offset(w * 0.08f, h * 0.25f), Offset(w * 0.08f, h * 0.86f), stroke)
                drawLine(Color(0xFF34A853), Offset(w * 0.92f, h * 0.25f), Offset(w * 0.92f, h * 0.86f), stroke)
                drawLine(Color(0xFFEA4335), Offset(w * 0.08f, h * 0.25f), Offset(w * 0.50f, h * 0.56f), stroke)
                drawLine(Color(0xFFEA4335), Offset(w * 0.50f, h * 0.56f), Offset(w * 0.92f, h * 0.25f), stroke)
            }
        } else if (packageName == "com.android.systemui") {
            GuardIcon(GuardIcons.Settings, null, modifier = Modifier.size((size * 0.72f).dp), tint = Color.White)
        } else if (packageName == "com.facebook.orca") {
            MessengerMark(color, size)
        } else if (packageName == "com.whatsapp") {
            HandsetMark(size)
        } else if (packageName == "org.telegram.messenger") {
            TelegramMark(size)
        } else if (packageName == "com.tencent.mm") {
            WeChatMark(color, size)
        } else {
            Text(
                text = Brand.short(packageName, appLabel),
                color = Color.White,
                fontSize = (size * 0.34f).sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

/** Messenger：白對話泡加一條品牌色閃電。 */
@Composable
private fun MessengerMark(color: Color, size: Int) {
    Canvas(Modifier.size((size * 0.78f).dp)) {
        val w = this.size.width
        val h = this.size.height
        drawCircle(Color.White, radius = w * 0.42f, center = Offset(w * 0.50f, h * 0.40f))
        drawPath(Path().apply {
            moveTo(w * 0.24f, h * 0.62f)
            lineTo(w * 0.14f, h * 0.98f)
            lineTo(w * 0.52f, h * 0.68f)
            close()
        }, Color.White)
        drawPath(Path().apply {
            moveTo(w * 0.58f, h * 0.16f)
            lineTo(w * 0.32f, h * 0.46f)
            lineTo(w * 0.48f, h * 0.46f)
            lineTo(w * 0.40f, h * 0.68f)
            lineTo(w * 0.74f, h * 0.34f)
            lineTo(w * 0.56f, h * 0.34f)
            close()
        }, color)
    }
}

/** WhatsApp：斜放的白色話筒，底色已經是品牌綠。 */
@Composable
private fun HandsetMark(size: Int) {
    Canvas(Modifier.size((size * 0.62f).dp)) {
        val w = this.size.width
        val h = this.size.height
        rotate(-38f, pivot = center) {
            val handset = Path().apply {
                addRoundRect(RoundRect(w * 0.16f, h * 0.06f, w * 0.84f, h * 0.32f, CornerRadius(w * 0.12f)))
                addRoundRect(RoundRect(w * 0.36f, h * 0.24f, w * 0.64f, h * 0.76f, CornerRadius(w * 0.08f)))
                addRoundRect(RoundRect(w * 0.16f, h * 0.68f, w * 0.84f, h * 0.94f, CornerRadius(w * 0.12f)))
            }
            drawPath(handset, Color.White)
        }
    }
}

/** Telegram：白紙飛機。 */
@Composable
private fun TelegramMark(size: Int) {
    Canvas(Modifier.size((size * 0.68f).dp)) {
        val w = this.size.width
        val h = this.size.height
        drawPath(Path().apply {
            moveTo(w * 0.02f, h * 0.44f)
            lineTo(w * 0.98f, h * 0.08f)
            lineTo(w * 0.60f, h * 0.96f)
            lineTo(w * 0.46f, h * 0.56f)
            close()
        }, Color.White)
        drawPath(Path().apply {
            moveTo(w * 0.46f, h * 0.56f)
            lineTo(w * 0.98f, h * 0.08f)
            lineTo(w * 0.68f, h * 0.56f)
            close()
        }, Color(0xFFB8E4FF))
    }
}

/** 微信：兩顆對話泡，眼睛用品牌綠挖空。 */
@Composable
private fun WeChatMark(color: Color, size: Int) {
    Canvas(Modifier.size((size * 0.78f).dp)) {
        val w = this.size.width
        val h = this.size.height
        drawCircle(Color.White, radius = w * 0.30f, center = Offset(w * 0.36f, h * 0.38f))
        drawCircle(Color.White, radius = w * 0.23f, center = Offset(w * 0.68f, h * 0.64f))
        drawCircle(color, radius = w * 0.045f, center = Offset(w * 0.27f, h * 0.36f))
        drawCircle(color, radius = w * 0.045f, center = Offset(w * 0.44f, h * 0.36f))
        drawCircle(color, radius = w * 0.034f, center = Offset(w * 0.61f, h * 0.62f))
        drawCircle(color, radius = w * 0.034f, center = Offset(w * 0.74f, h * 0.62f))
    }
}

@Composable
fun Modifier.screenBackground() = background(NG.base)

fun Modifier.archiveGrid() = background(NG.poster).drawBehind {
    val step = 18.dp.toPx()
    val grid = Color.White.copy(alpha = 0.075f)
    var x = step / 2
    while (x < size.width) {
        drawLine(grid, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
        x += step
    }
    var y = step / 2
    while (y < size.height) {
        drawLine(grid, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
        y += step
    }
}

@Composable
fun ArchiveArt(modifier: Modifier) {
    Image(painterResource(R.drawable.archive_folder), null, modifier, contentScale = ContentScale.Fit)
}

@Composable
fun Wordmark(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Box(Modifier.size(34.dp).background(NG.poster, NG.iconShapeSmall), contentAlignment = Alignment.Center) {
            GuardIcon(GuardIcons.Archive, null, Modifier.size(22.dp), NG.citron)
        }
        Text("MessageRecord", style = NG.brand, color = NG.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun IconAction(icon: GuardIcons, contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick, modifier.size(48.dp)) {
        GuardIcon(icon, contentDescription, Modifier.size(22.dp), NG.ink)
    }
}

@Composable
fun GuardSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescription: String,
    enabled: Boolean = true,
) {
    Switch(checked, onCheckedChange, Modifier.semantics { this.contentDescription = contentDescription }, enabled = enabled)
}

@Composable
fun StatusPill(blocked: Boolean, expanded: Boolean = false) {
    val fg = if (blocked) NG.danger else NG.allowed
    Row(
        Modifier.background(if (blocked) NG.dangerSoft else NG.allowedSoft, CircleShape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(Modifier.size(5.dp).background(fg, CircleShape))
        Text(if (blocked) (if (expanded) "已攔截" else "攔截") else (if (expanded) "已允許" else "允許"),
            style = NG.pill, color = fg)
    }
}

@Composable
fun RangeMenu(selected: TimeRange, onSelect: (TimeRange) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        Row(
            Modifier.clip(NG.chipShape).clickable(role = Role.Button, onClickLabel = "選擇時間範圍") { expanded = true }
                .heightIn(min = 48.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            GuardIcon(GuardIcons.Calendar, null, Modifier.size(15.dp), NG.accent)
            Text(selected.label, style = NG.caption, color = NG.accent)
            GuardIcon(GuardIcons.ChevronDown, null, Modifier.size(13.dp), NG.accent)
        }
        DropdownMenu(expanded, { expanded = false }, containerColor = NG.card) {
            TimeRange.entries.forEach { range ->
                DropdownMenuItem(
                    text = { Text(range.label, color = NG.ink) },
                    trailingIcon = { if (range == selected) GuardIcon(GuardIcons.CheckMark, null, Modifier.size(16.dp), NG.accent) },
                    onClick = { expanded = false; onSelect(range) },
                )
            }
        }
    }
}

@Composable
fun <T> TabStrip(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.selectableGroup()) {
        options.forEach { (value, title) ->
            val active = selected == value
            Box(
                Modifier.weight(1f).selectable(selected = active, role = Role.Tab, onClick = { onSelect(value) })
                    .heightIn(min = 48.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(title, modifier = Modifier.padding(vertical = 10.dp), style = NG.appName,
                    color = if (active) NG.accent else NG.inkMuted, textAlign = TextAlign.Center)
                if (active) Box(Modifier.align(Alignment.BottomCenter).width(28.dp).height(3.dp).background(NG.accent, CircleShape))
            }
        }
    }
}

@Composable
fun RecordFilters(selected: RecordFilter, onSelect: (RecordFilter) -> Unit, modifier: Modifier = Modifier) {
    TabStrip(
        listOf(RecordFilter.ALL to "全部", RecordFilter.BLOCKED to "已攔截", RecordFilter.ALLOWED to "已允許"),
        selected, onSelect, modifier,
    )
}

@Composable
fun SectionHeading(title: String, trailing: String? = null) {
    Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = NG.sectionTitle, color = NG.ink)
        HorizontalDivider(Modifier.weight(1f), color = NG.lineSoft)
        if (trailing != null) Text(trailing, style = NG.caption, color = NG.inkMuted)
    }
}

fun LazyListScope.datedRecords(
    records: List<NotificationRecord>,
    iconFor: (String) -> ImageBitmap?,
    onOpen: (NotificationRecord) -> Unit,
) {
    records.groupBy { Fmt.dayKey(it.postedAt) }.toSortedMap(reverseOrder()).forEach { (day, entries) ->
        item(key = "day-$day") { SectionHeading(Fmt.dayLabel(day), "${entries.size} 則") }
        items(entries, key = { it.id }) { record ->
            NotificationRow(record, iconFor(record.packageName), Fmt.time(record.postedAt)) { onOpen(record) }
        }
    }
}

@Composable
fun NotificationRow(record: NotificationRecord, icon: ImageBitmap?, time: String, onClick: () -> Unit) {
    val headline = record.title.ifBlank { record.text.ifBlank { record.appLabel } }
    Row(
        Modifier.fillMaxWidth().clip(NG.rowShape).background(NG.card)
            .border(1.dp, NG.lineSoft, NG.rowShape).clickable(onClick = onClick).padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppGlyph(record.packageName, record.appLabel, icon, size = 36)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(record.appLabel, Modifier.weight(1f), style = NG.caption, color = NG.inkMuted,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(time, style = NG.pill, fontFamily = FontFamily.Monospace, color = NG.inkMuted)
            }
            Text(headline, style = NG.appName, color = NG.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (record.text.isNotBlank() && record.text != headline) {
                Text(record.text, style = NG.summary, color = NG.inkMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            StatusPill(record.blocked)
        }
    }
}

@Composable
fun EmptyMessage(icon: GuardIcons, title: String, body: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(46.dp).background(NG.accentSoft, CircleShape), contentAlignment = Alignment.Center) {
            GuardIcon(icon, null, Modifier.size(22.dp), NG.accent)
        }
        Text(title, style = NG.appName, color = NG.ink, textAlign = TextAlign.Center)
        Text(body, style = NG.summary, color = NG.inkMuted, textAlign = TextAlign.Center)
    }
}
