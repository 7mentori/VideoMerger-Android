package com.videomerger.tablet.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.videomerger.tablet.R

private val Day = lightColorScheme(
    primary = Color(0xFF135BDD), onPrimary = Color.White,
    primaryContainer = Color(0xFFE0EEFF), onPrimaryContainer = Color(0xFF124B9A),
    secondary = Color(0xFF176D85), onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCECFF), onSecondaryContainer = Color(0xFF0649BE),
    tertiary = Color(0xFF007865), tertiaryContainer = Color(0xFFD5F6EE),
    background = Color(0xFFF1F6FD), onBackground = Color(0xFF102848),
    surface = Color.White, onSurface = Color(0xFF122B49),
    surfaceVariant = Color(0xFFE8F0FC), onSurfaceVariant = Color(0xFF506782),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color.White,
    surfaceContainer = Color(0xFFF4F8FF), surfaceContainerHigh = Color(0xFFEBF3FF),
    surfaceContainerHighest = Color(0xFFE2EDFC), surfaceTint = Color(0xFF135BDD),
    outlineVariant = Color(0xFFD7E4F4), outline = Color(0xFF718BAC),
    error = Color(0xFFBE3044)
)

private val Night = darkColorScheme(
    primary = Color(0xFF97C5FF), onPrimary = Color(0xFF062B64),
    primaryContainer = Color(0xFF173E71), onPrimaryContainer = Color(0xFFD7EAFF),
    secondary = Color(0xFF87DBED), onSecondary = Color(0xFF002D38),
    secondaryContainer = Color(0xFF1B457E), onSecondaryContainer = Color(0xFFD6EBFF),
    tertiary = Color(0xFF66DFC6), tertiaryContainer = Color(0xFF12473F),
    background = Color(0xFF091526), onBackground = Color(0xFFEDF5FF),
    surface = Color(0xFF12253C), onSurface = Color(0xFFEDF5FF),
    surfaceVariant = Color(0xFF1D3450), onSurfaceVariant = Color(0xFFB2C6E1),
    surfaceContainerLowest = Color(0xFF0D1C30), surfaceContainerLow = Color(0xFF12253C),
    surfaceContainer = Color(0xFF152B45), surfaceContainerHigh = Color(0xFF1B3553),
    surfaceContainerHighest = Color(0xFF244366), surfaceTint = Color(0xFF97C5FF),
    outlineVariant = Color(0xFF284361), outline = Color(0xFF829CBD),
    error = Color(0xFFFFACB2)
)

private val Type = Typography().let {
    it.copy(
        headlineSmall = it.headlineSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.sp),
        titleMedium = it.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelLarge = it.labelLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp),
        bodySmall = it.bodySmall.copy(fontSize = 13.sp, lineHeight = 19.sp, letterSpacing = 0.sp)
    )
}

@Composable
internal fun MergerTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) Night else Day,
        typography = Type,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(9.dp), small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(20.dp)
        ),
        content = content
    )
}

@Composable
internal fun BrandMark(size: Dp) {
    Box(Modifier.size(size).clip(RoundedCornerShape(28))) {
        Image(painterResource(R.drawable.launcher_background), null, Modifier.fillMaxSize())
        Image(painterResource(R.drawable.ic_launcher), null, Modifier.fillMaxSize().scale(1.31f))
    }
}

@Composable
internal fun SectionLabel(title: String, icon: ImageVector, accent: Color = MaterialTheme.colorScheme.primary) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(34.dp).background(accent.copy(alpha = .11f), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center) {
            Icon(icon, null, Modifier.size(20.dp), tint = accent)
        }
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
internal fun OverviewBanner() {
    BoxWithConstraints(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF123DA0), Color(0xFF1762D8), Color(0xFF168EC8))))
    ) {
        val artWidth = minOf(maxWidth * .37f, 340.dp)
        Box(Modifier.width(artWidth).height(122.dp).align(Alignment.CenterEnd), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(Color.White.copy(.08f), w * .65f, Offset(w * .75f, h * .92f))
                drawCircle(Color.White.copy(.07f), w * .47f, Offset(w * .33f, h * .04f))
                val frame = minOf(w * .65f, h * 1.15f)
                val x = (w - frame) / 2
                val y = (h - frame * .60f) / 2
                val radius = CornerRadius(frame * .09f)
                val window = Size(frame, frame * .60f)
                rotate(-13f) {
                    drawRoundRect(Color(0xFFA2FFF2), Offset(x - frame * .09f, y - 3.dp.toPx()), window, radius)
                }
                rotate(9f) {
                    drawRoundRect(Color.White.copy(.68f), Offset(x + frame * .10f, y), window, radius)
                }
                drawRoundRect(Color(0xFF123E97), Offset(x, y), window, radius)
                drawCircle(Color(0xFFFFE1A3), frame * .052f, Offset(x + frame * .77f, y + frame * .14f))
                val hills = Path().apply {
                    moveTo(x, y + frame * .42f)
                    lineTo(x + frame * .25f, y + frame * .19f)
                    lineTo(x + frame * .54f, y + frame * .44f)
                    lineTo(x + frame * .74f, y + frame * .28f)
                    lineTo(x + frame, y + frame * .45f)
                    lineTo(x + frame, y + frame * .49f)
                    lineTo(x, y + frame * .49f)
                    close()
                }
                drawPath(hills, Color(0xFF3688E8))
                drawRoundRect(Color(0xFF68F2DD), Offset(x + frame * .11f, y + frame * .529f),
                    Size(frame * .48f, frame * .023f), radius)
                drawCircle(Color.White, frame * .029f, Offset(x + frame * .59f, y + frame * .54f))
                drawCircle(Color.White, frame * .13f, center)
            }
            Icon(Icons.Rounded.PlayArrow, null, Modifier.size(minOf(artWidth * .14f, 29.dp)), tint = Color(0xFF135BDD))
        }
        Column(Modifier.align(Alignment.CenterStart).padding(start = 22.dp, end = artWidth, top = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(stringResource(R.string.overview), color = Color(0xFFBDEFFF), style = MaterialTheme.typography.labelLarge)
            Text(stringResource(R.string.app_name), color = Color.White, style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun SummaryValue(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 3.dp, bottom = 3.dp, end = 8.dp)) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}
