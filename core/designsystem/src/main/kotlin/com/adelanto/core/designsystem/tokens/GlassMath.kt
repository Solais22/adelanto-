package com.adelanto.core.designsystem.tokens

/**
 * Cómo afecta "Transparencia del vidrio" (0–100 %) a cada superficie:
 * a más transparencia, menos relleno, menos desenfoque y menos base bajo las barras.
 */
object GlassMath {

    fun fraction(percent: Int): Float = percent.coerceIn(0, 100) / 100f

    fun fillAlpha(percent: Int, isDark: Boolean): Float = if (isDark) {
        lerp(GlassTokens.Alpha.FillMax, GlassTokens.Alpha.FillMin, fraction(percent))
    } else {
        lerp(GlassTokens.Alpha.LightFillMax, GlassTokens.Alpha.LightFillMin, fraction(percent))
    }

    /** Opacidad de la base de las barras flotantes: nunca baja del mínimo de contraste. */
    fun floatingBaseAlpha(percent: Int): Float =
        lerp(GlassTokens.Alpha.FloatingBaseMax, GlassTokens.Alpha.FloatingBaseMin, fraction(percent))

    /** Posición entre el desenfoque máximo (0 %) y el mínimo (100 %). */
    fun blurDp(percent: Int): Float =
        lerp(GlassTokens.Blur.Max.value, GlassTokens.Blur.Min.value, fraction(percent))

    private fun lerp(start: Float, end: Float, t: Float): Float = start + (end - start) * t
}
