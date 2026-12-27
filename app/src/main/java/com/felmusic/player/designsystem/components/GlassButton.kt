package com.felmusic.player.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.felmusic.player.designsystem.theme.FelColors
import com.felmusic.player.designsystem.theme.FelMusicThemeTokens

/**
 * Tactile Liquid Glass pill button enforcing a minimum 48.dp touch target.
 */
@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = FelColors.Lavender,
    shape: Shape = RoundedCornerShape(999.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val glass = FelMusicThemeTokens.glassColors
    val fillStart = if (glass.isDark) {
        accentColor.copy(alpha = 0.38f)
    } else {
        accentColor.copy(alpha = 0.85f)
    }
    val fillEnd = if (glass.isDark) {
        glass.glassElevatedSurface
    } else {
        Color.White.copy(alpha = 0.78f)
    }

    val contentColor = if (glass.isDark) {
        MaterialTheme.colorScheme.onSurface
    } else {
        FelColors.PrimaryTextLight
    }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = glass.shadowTint,
                spotColor = glass.shadowTint
            )
            .clip(shape)
            .background(
                brush = Brush.linearGradient(colors = listOf(fillStart, fillEnd))
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(glass.glassBorderHighlight, glass.glassBorderEdge)
                ),
                shape = shape
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            ProvideTextStyle(value = MaterialTheme.typography.labelLarge) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        }
    }
}

/**
 * Circular Liquid Glass icon button with guaranteed 48.dp x 48.dp accessible target.
 */
@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    tintColor: Color? = null,
    iconTint: Color = MaterialTheme.colorScheme.onSurface
) {
    val glass = FelMusicThemeTokens.glassColors
    val fillTop = tintColor?.copy(alpha = if (glass.isDark) 0.42f else 0.72f)
        ?: glass.glassSurfaceTop

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .size(48.dp)
            .shadow(
                elevation = 6.dp,
                shape = CircleShape,
                ambientColor = glass.shadowTint,
                spotColor = glass.shadowTint
            )
            .clip(CircleShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(fillTop, glass.glassSurfaceBottom)
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(glass.glassBorderHighlight, glass.glassBorderEdge)
                ),
                shape = CircleShape
            )
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
    }
}
