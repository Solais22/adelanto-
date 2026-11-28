package com.amaranto.core.ui

import com.amaranto.core.designsystem.theme.GlassAccent
import com.amaranto.core.designsystem.theme.GlassSettings
import com.amaranto.core.designsystem.theme.GlassStyle
import com.amaranto.core.designsystem.theme.GlassThemeMode
import com.amaranto.data.preferences.AccentChoice
import com.amaranto.data.preferences.AppearancePreferences
import com.amaranto.data.preferences.StyleChoice
import com.amaranto.data.preferences.ThemeChoice

val AccentChoice.glassAccent: GlassAccent
    get() = when (this) {
        AccentChoice.Red -> GlassAccent.Red
        AccentChoice.Orange -> GlassAccent.Orange
        AccentChoice.Green -> GlassAccent.Green
        AccentChoice.Sky -> GlassAccent.Sky
        AccentChoice.Violet -> GlassAccent.Violet
        AccentChoice.Purple -> GlassAccent.Purple
        AccentChoice.Pink -> GlassAccent.Pink
    }

/** Convierte las preferencias guardadas en los ajustes que lee el tema. */
fun AppearancePreferences.toGlassSettings(): GlassSettings = GlassSettings(
    style = when (style) {
        StyleChoice.Material -> GlassStyle.Material
        StyleChoice.Glass -> GlassStyle.Glass
    },
    themeMode = when (theme) {
        ThemeChoice.System -> GlassThemeMode.System
        ThemeChoice.Light -> GlassThemeMode.Light
        ThemeChoice.Dark -> GlassThemeMode.Dark
    },
    accent = accent.glassAccent,
    dynamicColor = dynamicColor,
    transparencyPercent = transparencyPercent,
    animationSpeedPercent = animationSpeedPercent,
    amoled = amoled,
    bounceEnabled = bounce,
)
