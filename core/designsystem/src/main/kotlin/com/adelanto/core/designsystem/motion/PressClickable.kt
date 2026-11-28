package com.adelanto.core.designsystem.motion

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import com.adelanto.core.designsystem.theme.GlassStyle
import com.adelanto.core.designsystem.theme.LocalGlassSettings
import com.adelanto.core.designsystem.tokens.MotionTokens

/**
 * Pulsación con escala 0,96, respuesta háptica y semántica. Debe ir antes de los
 * modificadores de fondo para que toda la superficie se encoja.
 */
@Suppress("ComposableModifierFactory")
@Composable
fun Modifier.pressClickable(
    onClick: () -> Unit,
    role: Role = Role.Button,
    enabled: Boolean = true,
    onClickLabel: String? = null,
    onLongClickLabel: String? = null,
    onLongClick: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
): Modifier {
    val settings = LocalGlassSettings.current
    val haptics = LocalHapticFeedback.current
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale = animateFloatAsState(
        targetValue = if (pressed) MotionTokens.PressScale else 1f,
        animationSpec = settings.motionSpring(stiffness = MotionTokens.StiffnessMedium),
        label = "presion",
    )
    return this
        .graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        }
        .combinedClickable(
            interactionSource = source,
            indication = if (settings.style == GlassStyle.Material) ripple() else null,
            enabled = enabled,
            onClickLabel = onClickLabel,
            role = role,
            onLongClickLabel = onLongClickLabel,
            onLongClick = onLongClick,
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                onClick()
            },
        )
}
