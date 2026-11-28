package com.adelanto.core.ui

import com.adelanto.core.designsystem.theme.GlassAccent
import com.adelanto.core.designsystem.theme.GlassSettings
import com.adelanto.core.designsystem.theme.GlassStyle
import com.adelanto.core.designsystem.theme.GlassThemeMode
import com.adelanto.data.preferences.AccentChoice
import com.adelanto.data.preferences.AppearancePreferences
import com.adelanto.data.preferences.StyleChoice
import com.adelanto.data.preferences.ThemeChoice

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
