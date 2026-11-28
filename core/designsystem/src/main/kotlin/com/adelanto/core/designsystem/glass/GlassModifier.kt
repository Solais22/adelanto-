package com.adelanto.core.designsystem.glass

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.adelanto.core.designsystem.motion.LocalBounceSignal
import com.adelanto.core.designsystem.theme.GlassStyle
import com.adelanto.core.designsystem.theme.LocalGlassPalette
import com.adelanto.core.designsystem.theme.LocalGlassSettings
import com.adelanto.core.designsystem.tokens.GlassMath
import com.adelanto.core.designsystem.tokens.GlassTokens
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur

/**
 * Superficie de vidrio: sombra suave, desenfoque (solo [GlassElevation.Floating]),
 * relleno translúcido, borde claro y brillo en el filo superior.
 *
 * El desenfoque lo hace Haze: activo desde Android 12; antes dibuja el color de
 * respaldo translúcido. [tint] permite teñir la superficie (por ejemplo, con el acento).
 */
@Suppress("ComposableModifierFactory")
@Composable
fun Modifier.glass(
    shape: Shape,
    elevation: GlassElevation = GlassElevation.Card,
    tint: Color? = null,
): Modifier {
    val settings = LocalGlassSettings.current
    val palette = LocalGlassPalette.current
    val bounce = LocalBounceSignal.current
    val haze = LocalHazeSource.current
    val material = settings.style == GlassStyle.Material

    val shadowed = when (elevation) {
        GlassElevation.Flat -> this
        GlassElevation.Card -> softShadow(
            shape = shape,
            color = GlassTokens.Colors.Shadow.copy(alpha = GlassTokens.Alpha.Shadow),
            offset = GlassTokens.Shadow.Offset,
            spread = GlassTokens.Shadow.Spread,
        )
        GlassElevation.Floating -> softShadow(
            shape = shape,
            color = GlassTokens.Colors.Shadow.copy(alpha = GlassTokens.Alpha.ShadowFloating),
            offset = GlassTokens.Shadow.OffsetFloating,
            spread = GlassTokens.Shadow.SpreadFloating,
        )
    }
    val clipped = shadowed.clip(shape)

    if (material) {
        return clipped.background(tint ?: palette.solidSurface)
    }

    val floating = elevation == GlassElevation.Floating
    val base = palette.backgroundBottom
    val percent = settings.transparencyPercent
    val radius = GlassMath.blurDp(percent).dp
    val baseAlpha = GlassMath.floatingBaseAlpha(percent)

    val blurred = if (floating && haze != null) {
        // Los estilos de Haze se comparan por identidad: se recuerdan para no invalidar.
        val style = remember(base, radius, baseAlpha) {
            HazeBlurStyle {
                blurRadius(radius)
                noiseFactor(GlassTokens.Blur.Noise)
                backgroundColor(base)
                colorEffects(listOf(HazeColorEffect.tint(base.copy(alpha = baseAlpha))))
                fallbackColorEffect(
                    HazeColorEffect.tint(base.copy(alpha = GlassTokens.Alpha.FallbackBase)),
                )
            }
        }
        clipped.hazeBlur(input = HazeInput.Sources(haze), style = style)
    } else if (floating) {
        clipped.background(base.copy(alpha = GlassTokens.Alpha.FallbackBase))
    } else {
        clipped
    }

    val fill = GlassTokens.Colors.GlassWhite.copy(alpha = GlassMath.fillAlpha(percent, palette.isDark))
    val tinted = blurred.background(tint ?: fill)

    return tinted.drawWithContent {
        drawContent()
        val outline = shape.createOutline(size, layoutDirection, this)
        val stroke = GlassTokens.Stroke.Hairline.toPx() * 2f // la mitad exterior queda recortada
        // El borde se aviva mientras hay rebote; leerlo aquí solo vuelve a dibujar.
        val boost = bounce.intensity * GlassTokens.Alpha.BorderBounceBoost
        val borderColor = palette.border.copy(alpha = (palette.border.alpha + boost).coerceAtMost(1f))
        drawOutline(
            outline = outline,
            brush = Brush.verticalGradient(
                0f to palette.highlight.copy(
                    alpha = (palette.highlight.alpha + borderColor.alpha).coerceAtMost(1f),
                ),
                GlassTokens.Fraction.TopHighlightStop to borderColor,
                1f to borderColor,
            ),
            style = Stroke(width = stroke),
        )
    }
}
