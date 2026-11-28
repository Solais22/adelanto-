package com.adelanto.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.adelanto.core.designsystem.components.GlassCard
import com.adelanto.core.designsystem.icons.AdelantoIcons
import com.adelanto.core.designsystem.theme.LocalGlassPalette
import com.adelanto.core.designsystem.tokens.GlassTokens

/** Tarjeta "Crear nuevo documento". */
@Composable
internal fun CreateCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val palette = LocalGlassPalette.current
    GlassCard(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.M),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(GlassTokens.Size.RoundButton)
                    .background(palette.accent, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = AdelantoIcons.Plus,
                    contentDescription = null,
                    modifier = Modifier.size(GlassTokens.Size.Icon),
                    tint = palette.onAccent,
                )
            }
            Column {
                Text("Crear nuevo documento", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "En blanco o desde una plantilla",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.contentSecondary,
                )
            }
        }
    }
}
