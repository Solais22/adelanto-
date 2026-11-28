package com.adelanto.feature.settings

import androidx.compose.runtime.Composable
import com.adelanto.core.designsystem.components.GlassIconButton
import com.adelanto.core.designsystem.icons.AdelantoIcons

/** Flecha de atrás que va encima del título grande. */
@Composable
internal fun BackButton(onBack: () -> Unit) {
    GlassIconButton(icon = AdelantoIcons.Back, description = "Atrás", onClick = onBack)
}
