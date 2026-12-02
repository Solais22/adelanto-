package com.amaranto.feature.settings

import androidx.compose.runtime.Composable
import com.amaranto.core.designsystem.components.GlassIconButton
import com.amaranto.core.designsystem.icons.AmarantoIcons

/** Flecha de atrás que va encima del título grande. */
@Composable
fun BackButton(onBack: () -> Unit) {
    GlassIconButton(icon = AmarantoIcons.Back, description = "Atrás", onClick = onBack)
}
