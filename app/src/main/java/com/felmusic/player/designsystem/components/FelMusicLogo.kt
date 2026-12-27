package com.felmusic.player.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.felmusic.player.R
import com.felmusic.player.designsystem.theme.FelColors
import com.felmusic.player.designsystem.theme.FelMusicThemeTokens

/**
 * Original FelMusic brand mark combining a sculptural letter "F" with an eighth musical note
 * inside a soft pastel lavender frosted glass squircle.
 */
@Composable
fun FelMusicLogo(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val glass = FelMusicThemeTokens.glassColors
    val description = stringResource(R.string.cd_felmusic_logo)
    val cornerRadius = size * 0.30f
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = description }
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = glass.shadowTint,
                spotColor = glass.shadowTint
            )
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        FelColors.Lavender,
                        FelColors.SoftPink.copy(alpha = 0.85f)
                    )
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.92f),
                        Color.White.copy(alpha = 0.35f)
                    )
                ),
                shape = shape
            )
            .padding(size * 0.16f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // Subtle inner glass highlight arc
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.42f),
                        Color.Transparent
                    )
                ),
                topLeft = Offset.Zero,
                size = Size(w, h * 0.55f),
                cornerRadius = CornerRadius(w * 0.25f, w * 0.25f)
            )

            val strokeColor = Color(0xFF343344)
            val strokeWidth = w * 0.125f

            // Sculpted Letter "F"
            val fPath = Path().apply {
                moveTo(w * 0.24f, h * 0.84f)
                lineTo(w * 0.24f, h * 0.20f)
                lineTo(w * 0.64f, h * 0.20f)
                moveTo(w * 0.24f, h * 0.50f)
                lineTo(w * 0.52f, h * 0.50f)
            }
            drawPath(
                path = fPath,
                color = strokeColor,
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Musical Note stem & flag integrated beside F
            val stemX = w * 0.69f
            val stemTop = h * 0.34f
            val stemBottom = h * 0.76f
            drawLine(
                color = strokeColor,
                start = Offset(stemX, stemTop),
                end = Offset(stemX, stemBottom),
                strokeWidth = strokeWidth * 0.82f,
                cap = StrokeCap.Round
            )

            val flagPath = Path().apply {
                moveTo(stemX, stemTop)
                cubicTo(
                    w * 0.86f, h * 0.38f,
                    w * 0.88f, h * 0.49f,
                    w * 0.78f, h * 0.55f
                )
            }
            drawPath(
                path = flagPath,
                color = strokeColor,
                style = Stroke(
                    width = strokeWidth * 0.78f,
                    cap = StrokeCap.Round
                )
            )

            // Note head
            drawOval(
                color = strokeColor,
                topLeft = Offset(w * 0.45f, h * 0.66f),
                size = Size(w * 0.27f, h * 0.20f)
            )
        }
    }
}
