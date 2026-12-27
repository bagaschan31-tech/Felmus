package com.felmusic.player.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.felmusic.player.designsystem.theme.FelMusicThemeTokens

/**
 * Reusable frosted Liquid Glass container with translucent gradient fill,
 * crisp specular hairline border, and soft pastel-tinted elevation shadow.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    tintColor: Color? = null,
    elevation: Dp = 10.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = FelMusicThemeTokens.glassColors
    val topColor = if (tintColor != null) {
        tintColor.copy(alpha = if (glass.isDark) 0.34f else 0.52f)
    } else {
        glass.glassSurfaceTop
    }
    val bottomColor = if (tintColor != null) {
        glass.glassSurfaceBottom
    } else {
        glass.glassSurfaceBottom
    }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(role = Role.Button, onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = glass.shadowTint,
                spotColor = glass.shadowTint
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(topColor, bottomColor)
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        glass.glassBorderHighlight,
                        glass.glassBorderEdge
                    )
                ),
                shape = shape
            )
            .then(clickableModifier)
            .padding(contentPadding),
        content = content
    )
}
