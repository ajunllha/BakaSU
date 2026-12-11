package com.kaer.ksunext.ui.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * EasySU signature gradient: purple into pink, sampled from the collage artwork.
 * Used for card borders, the bottom-bar pill and the terminal send button so the
 * whole manager shares one accent treatment.
 */
@Composable
fun easySuGradientBrush(alpha: Float = 1f): Brush {
    val colors = MaterialTheme.colorScheme
    return Brush.linearGradient(
        listOf(
            colors.primary.copy(alpha = alpha),
            colors.secondary.copy(alpha = alpha)
        )
    )
}

/** Hairline gradient border that follows the EasySU purple-to-pink accent. */
@Composable
fun Modifier.easySuGradientBorder(
    shape: RoundedCornerShape,
    width: Dp = 1.dp,
    alpha: Float = 0.55f
): Modifier = this.border(width = width, brush = easySuGradientBrush(alpha), shape = shape)

/**
 * Staggered entrance for home cards: fade in while rising a little.
 * Implemented with graphicsLayer only, so layout never jumps while animating.
 */
@Composable
fun EasySuEntrance(index: Int, content: @Composable () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * 70L)
        shown = true
    }
    val progress by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "easySuEntrance$index"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = progress
                translationY = (1f - progress) * 42f
            }
    ) {
        content()
    }
}
