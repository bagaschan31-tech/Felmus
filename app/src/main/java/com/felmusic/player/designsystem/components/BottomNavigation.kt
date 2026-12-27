package com.felmusic.player.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.felmusic.player.designsystem.theme.FelMusicThemeTokens

@Immutable
data class GlassNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val accentColor: Color,
    val testTag: String
)

/**
 * Floating pastel Liquid Glass bottom navigation bar respecting system navigation bar insets.
 */
@Composable
fun BottomNavigation(
    items: List<GlassNavItem>,
    selectedRoute: String,
    onItemSelected: (GlassNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = FelMusicThemeTokens.glassColors
    val barShape = RoundedCornerShape(28.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 14.dp,
                    shape = barShape,
                    ambientColor = glass.shadowTint,
                    spotColor = glass.shadowTint
                )
                .clip(barShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(glass.glassElevatedSurface, glass.glassSurfaceBottom)
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(glass.glassBorderHighlight, glass.glassBorderEdge)
                    ),
                    shape = barShape
                )
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = item.route == selectedRoute
                val pillColor by animateColorAsState(
                    targetValue = if (selected) {
                        item.accentColor.copy(alpha = if (glass.isDark) 0.34f else 0.72f)
                    } else {
                        Color.Transparent
                    },
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "nav_pill_color"
                )
                val contentTint by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        glass.subtleText
                    },
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "nav_content_tint"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(pillColor)
                        .clickable(role = Role.Tab) { onItemSelected(item) }
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                        .testTag(item.testTag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        tint = contentTint,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = contentTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Side navigation rail variant for landscape and expanded tablet displays.
 */
@Composable
fun GlassNavigationRail(
    items: List<GlassNavItem>,
    selectedRoute: String,
    onItemSelected: (GlassNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = FelMusicThemeTokens.glassColors
    val railShape = RoundedCornerShape(28.dp)

    Column(
        modifier = modifier
            .fillMaxHeight()
            .padding(start = 12.dp, top = 12.dp, bottom = 12.dp)
            .width(88.dp)
            .shadow(
                elevation = 12.dp,
                shape = railShape,
                ambientColor = glass.shadowTint,
                spotColor = glass.shadowTint
            )
            .clip(railShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(glass.glassElevatedSurface, glass.glassSurfaceBottom)
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(glass.glassBorderHighlight, glass.glassBorderEdge)
                ),
                shape = railShape
            )
            .padding(vertical = 16.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        items.forEach { item ->
            val selected = item.route == selectedRoute
            val pillColor by animateColorAsState(
                targetValue = if (selected) {
                    item.accentColor.copy(alpha = if (glass.isDark) 0.34f else 0.72f)
                } else {
                    Color.Transparent
                },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "rail_pill_color"
            )
            val contentTint = if (selected) {
                MaterialTheme.colorScheme.onSurface
            } else {
                glass.subtleText
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(pillColor)
                    .clickable(role = Role.Tab) { onItemSelected(item) }
                    .padding(vertical = 8.dp, horizontal = 4.dp)
                    .testTag("${item.testTag}_rail"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                    tint = contentTint,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = contentTint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
