package com.amaranto.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.amaranto.core.designsystem.components.GlassAvatar
import com.amaranto.core.designsystem.components.GlassCard
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.tokens.GlassTokens

/** Tarjeta de perfil de la parte superior de Ajustes. */
@Composable
internal fun ProfileCard(name: String, onEdit: () -> Unit, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier.fillMaxWidth(), onClick = onEdit) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.M),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassAvatar(name = name, size = GlassTokens.Size.ProfileCircle)
            Column(Modifier.weight(1f)) {
                Text(
                    text = name.ifBlank { "Tu nombre" },
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (name.isBlank()) "Toca para añadirlo" else "Toca para cambiar tu nombre",
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalGlassPalette.current.contentSecondary,
                )
            }
            Icon(AmarantoIcons.Edit, contentDescription = null)
        }
    }
}
