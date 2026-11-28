package com.adelanto.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.adelanto.core.designsystem.tokens.GlassTokens

/** Colores ya resueltos para el modo (claro, oscuro, AMOLED) y el acento activos. */
@Immutable
data class GlassPalette(
    val isDark: Boolean,
    val backgroundTop: Color,
    val backgroundMiddle: Color,
    val backgroundBottom: Color,
    val blobPink: Color,
    val blobSky: Color,
    val blobAlpha: Float,
    val content: Color,
    val contentSecondary: Color,
    val contentTertiary: Color,
    val accent: Color,
    val onAccent: Color,
    val sheet: Color,
    /** Relleno opaco de las superficies en el estilo Material. */
    val solidSurface: Color,
    val border: Color,
    val highlight: Color,
    val divider: Color,
)

/** Texto oscuro sobre acentos claros (naranja, verde, celeste) para conservar el contraste. */
private const val LightAccentLuminance = 0.36f

fun onColorFor(background: Color): Color = if (background.luminance() > LightAccentLuminance) {
    GlassTokens.Colors.OnLight
} else {
    GlassTokens.Colors.OnDark
}

fun glassPalette(isDark: Boolean, amoled: Boolean, accent: Color): GlassPalette {
    val black = isDark && amoled
    val content = if (isDark) GlassTokens.Colors.OnDark else GlassTokens.Colors.OnLight
    val borderAlpha = if (isDark) GlassTokens.Alpha.Border else GlassTokens.Alpha.LightBorder
    val sheet = when {
        black -> GlassTokens.Colors.SheetAmoled
        isDark -> GlassTokens.Colors.SheetDark
        else -> GlassTokens.Colors.SheetLight
    }
    return GlassPalette(
        isDark = isDark,
        backgroundTop = when {
            black -> GlassTokens.Colors.AmoledBackground
            isDark -> GlassTokens.Colors.DarkBackgroundTop
            else -> GlassTokens.Colors.LightBackgroundTop
        },
        backgroundMiddle = when {
            black -> GlassTokens.Colors.AmoledBackground
            isDark -> GlassTokens.Colors.DarkBackgroundMiddle
            else -> GlassTokens.Colors.LightBackgroundMiddle
        },
        backgroundBottom = when {
            black -> GlassTokens.Colors.AmoledBackground
            isDark -> GlassTokens.Colors.DarkBackgroundBottom
            else -> GlassTokens.Colors.LightBackgroundBottom
        },
        blobPink = GlassTokens.Colors.BlobPink,
        blobSky = GlassTokens.Colors.BlobSky,
        blobAlpha = when {
            black -> GlassTokens.Alpha.BlobAmoled
            isDark -> GlassTokens.Alpha.BlobDark
            else -> GlassTokens.Alpha.BlobLight
        },
        content = content,
        contentSecondary = content.copy(alpha = GlassTokens.Alpha.ContentSecondary),
        contentTertiary = content.copy(alpha = GlassTokens.Alpha.ContentTertiary),
        accent = accent,
        onAccent = onColorFor(accent),
        sheet = sheet,
        solidSurface = sheet,
        border = GlassTokens.Colors.GlassWhite.copy(alpha = borderAlpha),
        highlight = GlassTokens.Colors.GlassWhite.copy(alpha = GlassTokens.Alpha.Highlight),
        divider = content.copy(alpha = GlassTokens.Alpha.Divider),
    )
}

val LocalGlassPalette = staticCompositionLocalOf {
    glassPalette(isDark = true, amoled = false, accent = GlassAccent.Violet.color)
}
