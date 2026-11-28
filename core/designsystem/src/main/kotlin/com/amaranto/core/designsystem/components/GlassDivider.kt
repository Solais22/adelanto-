package com.amaranto.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.tokens.GlassTokens

/** Línea fina que separa filas dentro de una tarjeta. */
@Composable
fun GlassDivider(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(GlassTokens.Stroke.Hairline)
            .background(LocalGlassPalette.current.content.copy(alpha = GlassTokens.Alpha.Divider)),
    )
}

@LightDarkPreviews
@Composable
private fun GlassDividerPreview() = GlassPreview {
    Text("Arriba")
    GlassDivider()
    Text("Abajo")
}
