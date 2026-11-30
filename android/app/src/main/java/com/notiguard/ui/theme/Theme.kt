package com.notiguard.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Paper = lightColorScheme(
    primary = Color(0xFF4546B2), onPrimary = Color.White,
    primaryContainer = Color(0xFFE9E8FD), onPrimaryContainer = Color(0xFF37378C),
    secondary = Color(0xFF356753), secondaryContainer = Color(0xFFE0EFE5),
    background = Color(0xFFF7F6F1), onBackground = Color(0xFF222331),
    surface = Color(0xFFFFFEFA), onSurface = Color(0xFF222331),
    surfaceVariant = Color(0xFFEFEFE7), onSurfaceVariant = Color(0xFF575865),
    surfaceContainer = Color(0xFFFFFEFA),
    outline = Color(0xFF767682), outlineVariant = Color(0xFFDADAD2),
    error = Color(0xFFA13F30), errorContainer = Color(0xFFFBE4DB),
)

private val Night = darkColorScheme(
    primary = Color(0xFFC2C1FF), onPrimary = Color(0xFF25256F),
    primaryContainer = Color(0xFF34345B), onPrimaryContainer = Color(0xFFD5D4FF),
    secondary = Color(0xFF9DD4B5), secondaryContainer = Color(0xFF223B30),
    background = Color(0xFF191A23), onBackground = Color(0xFFF3F1E9),
    surface = Color(0xFF22232D), onSurface = Color(0xFFF3F1E9),
    surfaceVariant = Color(0xFF2D2E39), onSurfaceVariant = Color(0xFFC6C5CE),
    surfaceContainer = Color(0xFF292A35),
    outline = Color(0xFF9998A8), outlineVariant = Color(0xFF41414D),
    error = Color(0xFFFFB4A2), errorContainer = Color(0xFF502E2B),
)

object NG {
    val base @Composable get() = MaterialTheme.colorScheme.background
    val card @Composable get() = MaterialTheme.colorScheme.surface
    val lineSoft @Composable get() = MaterialTheme.colorScheme.outlineVariant
    val ink @Composable get() = MaterialTheme.colorScheme.onSurface
    val inkMuted @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
    val accent @Composable get() = MaterialTheme.colorScheme.primary
    val accentSoft @Composable get() = MaterialTheme.colorScheme.primaryContainer
    val allowed @Composable get() = MaterialTheme.colorScheme.secondary
    val allowedSoft @Composable get() = MaterialTheme.colorScheme.secondaryContainer
    val danger @Composable get() = MaterialTheme.colorScheme.error
    val dangerSoft @Composable get() = MaterialTheme.colorScheme.errorContainer

    val poster = Color(0xFF4041A0)
    val citron = Color(0xFFE7F398)

    val cardShape = RoundedCornerShape(20.dp)
    val rowShape = RoundedCornerShape(14.dp)
    val buttonShape = RoundedCornerShape(14.dp)
    val iconShape = RoundedCornerShape(12.dp)
    val iconShapeSmall = RoundedCornerShape(9.dp)
    val chipShape = RoundedCornerShape(10.dp)

    val brand = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.1).sp)
    val navTitle = TextStyle(fontSize = 22.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold)
    val statValue = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Medium, fontFamily = FontFamily.Monospace)
    val sectionTitle = TextStyle(fontSize = 18.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold)
    val appName = TextStyle(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold)
    val body = TextStyle(fontSize = 15.sp, lineHeight = 24.sp)
    val summary = TextStyle(fontSize = 14.sp, lineHeight = 20.sp)
    val caption = TextStyle(fontSize = 13.sp, lineHeight = 18.sp)
    val pill = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium)
}

@Composable
fun NotiGuardTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) Night else Paper, content = content)
}
