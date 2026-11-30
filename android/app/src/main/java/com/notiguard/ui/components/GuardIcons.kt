package com.notiguard.ui.components

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import com.notiguard.ui.theme.NG

enum class GuardIcons(private val outline: String) {
    Archive("M3 9h18v11H3z M2 5h20v4H2z M9 13h6"),
    Shield("M12 2.8l8 3v5.6c0 4.5-3.2 7.6-8 10-4.8-2.4-8-5.5-8-10V5.8z M8.8 11.6l2.1 2.2 4.4-4.5"),
    Clock("M21 12a9 9 0 1 1-18 0a9 9 0 1 1 18 0z M12 7v5l3.2 2"),
    Message("M4 4h16v13H9l-5 4z M8 8h8 M8 12h5"),
    CheckMark("M4 12l5.3 5.3L20 6.5"),
    Back("M19 12H5 M11 5l-7 7 7 7"),
    Arrow("M4 12h15 M13 5l7 7-7 7"),
    ChevronRight("M9 5l7 7-7 7"),
    ChevronDown("M6 9l6 6 6-6"),
    Chart("M4 20h16 M6 16v-5 M12 16V4 M18 16V8"),
    Settings("M3 7h4m6 0h8 M3 17h10m6 0h2 M13 7a3 3 0 1 1-6 0a3 3 0 1 1 6 0z M19 17a3 3 0 1 1-6 0a3 3 0 1 1 6 0z"),
    Search("M17 10a7 7 0 1 1-14 0a7 7 0 1 1 14 0z M15.2 15.2L21 21"),
    Close("M6 6l12 12 M18 6L6 18"),
    More("M5 11a1 1 0 1 1 0 2a1 1 0 1 1 0-2z M12 11a1 1 0 1 1 0 2a1 1 0 1 1 0-2z M19 11a1 1 0 1 1 0 2a1 1 0 1 1 0-2z"),
    Filter("M3 5h18l-7 8v5l-4 2v-7z"),
    Calendar("M4 6h16v14H4z M4 10h16 M8 3v5 M16 3v5 M8 14h3"),
    Export("M12 15V3 M7.5 7.5L12 3l4.5 4.5 M4 14v6h16v-6"),
    Trash("M3 6h18 M9 6V3h6v3 M6 6l1 14h10l1-14 M10 10v6 M14 10v6"),
    Info("M21 12a9 9 0 1 1-18 0a9 9 0 1 1 18 0z M12 11v5 M12 7.5v.2"),
    Apps("M3.5 3.5h6v6h-6z M14.5 3.5h6v6h-6z M3.5 14.5h6v6h-6z M14.5 14.5h6v6h-6z");

    val vector by lazy {
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            addPath(
                pathData = PathParser().parsePathString(outline).toNodes(),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }.build()
    }
}

@Composable
fun GuardIcon(
    icon: GuardIcons,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = NG.inkMuted,
) {
    Icon(icon.vector, contentDescription, modifier = modifier, tint = tint)
}
