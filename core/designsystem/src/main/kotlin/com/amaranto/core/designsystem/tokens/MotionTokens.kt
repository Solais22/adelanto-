package com.amaranto.core.designsystem.tokens

/** Valores de movimiento. Los resortes reales se crean en el paquete motion, según la velocidad elegida. */
object MotionTokens {
    // Rebote en los bordes: un solo rebote visible.
    const val BounceDamping = 0.6f
    const val RubberBandCoefficient = 0.55f
    const val BounceMaxContentScale = 0.03f

    // Barra inferior.
    const val PillDamping = 0.7f
    const val PillMaxStretch = 0.28f
    const val IconPopPeak = 1.12f

    // Presión.
    const val PressScale = 0.96f
    const val ToggleKnobStretch = 1.25f
    const val SliderThumbPressScale = 1.15f

    // Resortes generales (rigidez a velocidad 100 %).
    const val StiffnessMediumLow = 400f
    const val StiffnessMedium = 1500f
    const val GeneralDamping = 0.85f

    // Solo los fundidos usan tween (milisegundos a velocidad 100 %).
    const val FadeMillis = 220
    const val StaggerStepMillis = 40
    const val StaggerMaxItems = 10
    const val StaggerOffsetFraction = 0.25f

    // Editor.
    const val CaretBlinkMillis = 530
    const val NoticeMillis = 2_500
    const val ZoomIndicatorMillis = 1_200

    /** Cuánto se ve el nombre de un botón tras mantenerlo presionado. */
    const val HintMillis = 2_000

    // Transiciones de navegación.
    const val ForwardScale = 0.96f
    const val PredictiveExitScale = 0.90f
    const val PredictiveSlideFraction = 0.12f
    // Tramo de animación que recorre el gesto Atrás y punto a partir del cual se desvanece
    // la pantalla que se va: antes de él sigue siendo la que se ve.
    const val BackGestureMillis = 350
    const val BackGestureFadeStart = 0.8f

    // Rango del control "Velocidad de animación" (porcentaje).
    const val SpeedMinPercent = 50
    const val SpeedMaxPercent = 150
}
