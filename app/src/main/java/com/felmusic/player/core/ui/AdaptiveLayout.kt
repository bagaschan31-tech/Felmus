package com.felmusic.player.core.ui

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class FelWindowWidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED
}

@Immutable
data class FelAdaptiveMetrics(
    val widthClass: FelWindowWidthClass,
    val useNavigationRail: Boolean,
    val horizontalPadding: Dp,
    val albumCardWidth: Dp,
    val isWideHeroLayout: Boolean
)

fun computeAdaptiveMetrics(maxWidth: Dp, maxHeight: Dp): FelAdaptiveMetrics {
    val widthClass = when {
        maxWidth < 600.dp -> FelWindowWidthClass.COMPACT
        maxWidth < 840.dp -> FelWindowWidthClass.MEDIUM
        else -> FelWindowWidthClass.EXPANDED
    }
    val isLandscapeLike = maxWidth > maxHeight && maxWidth >= 560.dp
    return FelAdaptiveMetrics(
        widthClass = widthClass,
        useNavigationRail = widthClass == FelWindowWidthClass.EXPANDED || isLandscapeLike,
        horizontalPadding = when (widthClass) {
            FelWindowWidthClass.COMPACT -> if (maxWidth < 360.dp) 14.dp else 18.dp
            FelWindowWidthClass.MEDIUM -> 24.dp
            FelWindowWidthClass.EXPANDED -> 32.dp
        },
        albumCardWidth = when (widthClass) {
            FelWindowWidthClass.COMPACT -> if (maxWidth < 360.dp) 140.dp else 156.dp
            FelWindowWidthClass.MEDIUM -> 172.dp
            FelWindowWidthClass.EXPANDED -> 184.dp
        },
        isWideHeroLayout = widthClass != FelWindowWidthClass.COMPACT || isLandscapeLike
    )
}
