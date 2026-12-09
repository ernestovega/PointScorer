package com.etologic.pointscorer.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import com.etologic.pointscorer.resources.Res
import com.etologic.pointscorer.resources.bg_wood
import com.etologic.pointscorer.resources.rock_on
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource

val Orange = Color(0xFFFF6D00)
val UpGreen = Color(0xFF00CC41)
val DownRed = Color(0xFFDA0000)

/** Colours a player can pick for their name and points, as ARGB. */
val PlayerColors: List<Long> = listOf(
    0xFFFFFFFF, // white
    0xFFDA0000, // red
    0xFFFF6D00, // orange
    0xFFFFEB3B, // yellow
    0xFF00CC41, // green
    0xFF1D9BFF, // blue
    0xFFA260FF, // purple
    0xFFFF00E3, // pink
    0xFF000000, // black
)
const val DEFAULT_PLAYER_COLOR: Long = 0xFFFFFFFF

@Composable
fun scoreFontFamily(): FontFamily = FontFamily(Font(Res.font.rock_on))

@Composable
fun PointScorerTheme(content: @Composable () -> Unit) {
    val score = scoreFontFamily()
    val base = Typography()
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Orange,
            onPrimary = Color.Black,
            // Without these the FAB and tonal buttons get Material's default purple.
            primaryContainer = Orange,
            onPrimaryContainer = Color.Black,
            secondary = Orange,
            secondaryContainer = Color(0xFF5C3A1E),
            onSecondaryContainer = Color.White,
            tertiary = UpGreen,
            error = Color(0xFFFF5449),
        ),
        typography = base.copy(
            displayLarge = base.displayLarge.withFont(score),
            displayMedium = base.displayMedium.withFont(score),
            displaySmall = base.displaySmall.withFont(score),
            headlineLarge = base.headlineLarge.withFont(score),
            headlineMedium = base.headlineMedium.withFont(score),
            headlineSmall = base.headlineSmall.withFont(score),
            titleLarge = base.titleLarge.withFont(score),
        ),
        content = content,
    )
}

private fun TextStyle.withFont(fontFamily: FontFamily) = copy(fontFamily = fontFamily)

/** The wooden table behind every screen. */
@Composable
fun WoodBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.fillMaxSize()) {
        Image(
            painter = painterResource(Res.drawable.bg_wood),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        content()
    }
}
