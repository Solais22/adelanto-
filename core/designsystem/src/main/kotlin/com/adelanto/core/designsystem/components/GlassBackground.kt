package com.adelanto.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.adelanto.core.designsystem.theme.LocalGlassPalette
import com.adelanto.core.designsystem.tokens.GlassTokens

/** Posición (fracción del ancho y del alto) y radio (fracción del ancho) de una mancha. */
private data class Blob(val x: Float, val y: Float, val radius: Float, val pink: Boolean)

private val Blobs = listOf(
    Blob(x = 0.02f, y = 0.36f, radius = 0.75f, pink = true),
    Blob(x = 0.68f, y = 0.02f, radius = 0.60f, pink = true),
    Blob(x = 1.00f, y = 0.64f, radius = 0.65f, pink = false),
)

/**
 * Fondo de la app: degradado diagonal con manchas rosa y celeste. Las manchas son
 * degradados radiales (ya difusos), así no hace falta desenfocar en cada cuadro.
 */
@Composable
fun GlassBackground(modifier: Modifier = Modifier) {
    val palette = LocalGlassPalette.current
    Box(
        modifier.drawWithCache {
            val base = Brush.linearGradient(
                colors = listOf(
                    palette.backgroundTop,
                    palette.backgroundMiddle,
                    palette.backgroundBottom,
                ),
                start = Offset.Zero,
                end = Offset(size.width * 0.45f, size.height),
            )
            val blobs = Blobs.map { blob ->
                val center = Offset(size.width * blob.x, size.height * blob.y)
                val radius = (size.width * blob.radius).coerceAtLeast(1f)
                val color = if (blob.pink) palette.blobPink else palette.blobSky
                Triple(
                    Brush.radialGradient(
                        colors = listOf(color.copy(alpha = palette.blobAlpha), Color.Transparent),
                        center = center,
                        radius = radius,
                    ),
                    center,
                    radius,
                )
            }
            onDrawBehind {
                drawRect(base)
                blobs.forEach { (brush, center, radius) -> drawCircle(brush, radius, center) }
            }
        },
    )
}

@LightDarkPreviews
@Composable
private fun GlassBackgroundPreview() = GlassPreview {
    GlassBackground(Modifier.size(GlassTokens.Size.GridCell))
}
