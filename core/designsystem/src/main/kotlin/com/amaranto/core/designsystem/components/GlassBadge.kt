package com.amaranto.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.amaranto.core.designsystem.glass.GlassElevation
import com.amaranto.core.designsystem.glass.glass
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.tokens.GlassTokens

/** Etiqueta pequeña en píldora ("Predeterminado", "Sugerido"). */
@Composable
fun GlassBadge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalGlassPalette.current.content,
) {
    Box(
        modifier = modifier
            .glass(CircleShape, GlassElevation.Flat)
            .heightIn(min = GlassTokens.Size.BadgeHeight)
            .padding(horizontal = GlassTokens.Space.S + GlassTokens.Space.Xs),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

@LightDarkPreviews
@Composable
private fun GlassBadgePreview() = GlassPreview { GlassBadge("Sugerido") }
