package com.etologic.pointscorer.ui.game

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.etologic.pointscorer.data.BackgroundPhotos
import com.etologic.pointscorer.data.PlayerBackground
import com.etologic.pointscorer.resources.Res
import com.etologic.pointscorer.resources.bg_wood
import com.etologic.pointscorer.resources.shield
import org.jetbrains.compose.resources.painterResource

/**
 * The shield (plain or tinted) or the player's own picture, filling [modifier].
 * [shieldModifier] is applied to the shield only, for its entrance animation.
 */
@Composable
fun PlayerBackgroundView(
    background: String,
    modifier: Modifier = Modifier,
    shieldPadding: Dp = 0.dp,
    shieldModifier: Modifier = Modifier,
) {
    val photo = PlayerBackground.photoFileName(background)?.let(BackgroundPhotos::pathOf)
    Box(modifier) {
        when {
            photo != null -> {
                AsyncImage(
                    model = photo,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                // Keeps the name and the points readable on any picture.
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
            }
            background == PlayerBackground.NONE -> Unit
            else -> {
                val tint = PlayerBackground.SHIELDS[background] ?: 0L
                Image(
                    painter = painterResource(Res.drawable.shield),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    // Paints the colour over the metal while keeping its light and shadows.
                    colorFilter = if (tint != 0L) ColorFilter.tint(Color(tint).copy(alpha = 0.5f), BlendMode.SrcAtop) else null,
                    modifier = Modifier.fillMaxSize().padding(shieldPadding).then(shieldModifier),
                )
            }
        }
    }
}

/** A small preview of a background on the wood, to pick from. */
@Composable
fun BackgroundOption(
    background: String,
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier
            .size(56.dp)
            .clip(shape)
            .border(if (selected) 3.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Gray, shape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = label }
            .testTag("background_$background"),
    ) {
        Image(painterResource(Res.drawable.bg_wood), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        PlayerBackgroundView(background, Modifier.fillMaxSize(), shieldPadding = 6.dp)
    }
}
