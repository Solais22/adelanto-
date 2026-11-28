package com.adelanto.core.designsystem.glass

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import com.adelanto.core.designsystem.tokens.GlassTokens

/**
 * Sombra suave dibujada solo por fuera de la forma. La sombra de elevación estándar
 * se transparenta bajo un relleno translúcido y mancha el interior del vidrio.
 */
internal fun Modifier.softShadow(
    shape: Shape,
    color: Color,
    offset: Dp,
    spread: Dp,
): Modifier = drawWithCache {
    val outline = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
    val layers = GlassTokens.Shadow.Layers
    val layerColor = color.copy(alpha = color.alpha / layers)
    val strokes = List(layers) { Stroke(width = spread.toPx() * 2f * (it + 1) / layers) }
    val offsetPx = offset.toPx()

    onDrawBehind {
        clipPath(outline, ClipOp.Difference) {
            translate(top = offsetPx) {
                strokes.forEach { drawPath(outline, layerColor, style = it) }
            }
        }
    }
}
