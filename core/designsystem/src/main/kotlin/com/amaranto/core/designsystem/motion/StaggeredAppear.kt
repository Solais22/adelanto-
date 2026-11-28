package com.amaranto.core.designsystem.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.amaranto.core.designsystem.theme.LocalGlassSettings
import com.amaranto.core.designsystem.tokens.MotionTokens

/** Entrada escalonada (fundido + deslizamiento) que ocurre una sola vez por elemento. */
@Suppress("ComposableModifierFactory")
@Composable
fun Modifier.staggeredAppear(index: Int): Modifier {
    val settings = LocalGlassSettings.current
    var shown by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (shown || settings.animationsRemoved) 1f else 0f) }

    LaunchedEffect(Unit) {
        if (progress.value < 1f) {
            val step = index.coerceIn(0, MotionTokens.StaggerMaxItems) * MotionTokens.StaggerStepMillis
            progress.animateTo(1f, settings.fadeSpec(delayMillis = step))
        }
        shown = true
    }

    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * size.height * MotionTokens.StaggerOffsetFraction
    }
}
