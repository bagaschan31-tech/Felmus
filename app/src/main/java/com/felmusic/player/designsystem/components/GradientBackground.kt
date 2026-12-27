package com.felmusic.player.designsystem.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.felmusic.player.designsystem.theme.FelMusicThemeTokens
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ambient pastel Liquid Glass backdrop rendered on Compose Canvas.
 * Uses radial gradient orbs rather than expensive full-screen RenderEffect blurs
 * so mid-range Android devices maintain smooth scrolling.
 */
@Composable
fun GradientBackground(
    modifier: Modifier = Modifier,
    animateOrbs: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = FelMusicThemeTokens.glassColors
    val baseColor = MaterialTheme.colorScheme.background

    val phase = if (animateOrbs) {
        val transition = rememberInfiniteTransition(label = "ambient_orb_drift")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "orb_phase"
        )
        value
    } else {
        0f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseColor)
            .drawBehind {
                val w = size.width
                val h = size.height
                val driftX = cos(phase) * w * 0.035f
                val driftY = sin(phase) * h * 0.025f

                // Top-left Lavender ambient glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glass.orbLavender.copy(alpha = if (glass.isDark) 0.55f else 0.72f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.16f + driftX, h * 0.12f - driftY),
                        radius = w * 0.75f
                    ),
                    center = Offset(w * 0.16f + driftX, h * 0.12f - driftY),
                    radius = w * 0.75f
                )

                // Top-right Soft Pink + Cream warm highlight
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glass.orbSoftPink.copy(alpha = if (glass.isDark) 0.48f else 0.68f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.88f - driftX, h * 0.22f + driftY),
                        radius = w * 0.68f
                    ),
                    center = Offset(w * 0.88f - driftX, h * 0.22f + driftY),
                    radius = w * 0.68f
                )

                // Mid-left Baby Blue aura
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glass.orbBabyBlue.copy(alpha = if (glass.isDark) 0.42f else 0.62f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.12f - driftY, h * 0.54f + driftX),
                        radius = w * 0.62f
                    ),
                    center = Offset(w * 0.12f - driftY, h * 0.54f + driftX),
                    radius = w * 0.62f
                )

                // Bottom-right Mint + Peach glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glass.orbMint.copy(alpha = if (glass.isDark) 0.44f else 0.58f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.82f + driftX, h * 0.78f - driftY),
                        radius = w * 0.70f
                    ),
                    center = Offset(w * 0.82f + driftX, h * 0.78f - driftY),
                    radius = w * 0.70f
                )

                // Subtle bottom-center Cream/Peach warmth
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glass.orbPeach.copy(alpha = if (glass.isDark) 0.30f else 0.45f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.45f, h * 0.94f),
                        radius = w * 0.58f
                    ),
                    center = Offset(w * 0.45f, h * 0.94f),
                    radius = w * 0.58f
                )
            },
        content = content
    )
}
