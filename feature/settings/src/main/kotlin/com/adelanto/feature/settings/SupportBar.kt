package com.adelanto.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.adelanto.core.designsystem.components.GlassCard
import com.adelanto.core.designsystem.components.GlassIconButton
import com.adelanto.core.designsystem.glass.GlassElevation
import com.adelanto.core.designsystem.icons.AdelantoIcons
import com.adelanto.core.designsystem.theme.LocalGlassPalette
import com.adelanto.core.designsystem.tokens.GlassTokens

/** Barra opcional "Apoya el desarrollo"; se puede cerrar para siempre. */
@Composable
internal fun SupportBar(onClick: () -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(
            start = GlassTokens.Space.M,
            end = GlassTokens.Space.S,
            top = GlassTokens.Space.S,
            bottom = GlassTokens.Space.S,
        ),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.M),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = AdelantoIcons.Heart,
                contentDescription = null,
                tint = LocalGlassPalette.current.accent,
            )
            Text(
                text = "Apoya el desarrollo",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            GlassIconButton(
                icon = AdelantoIcons.Close,
                description = "Ocultar el aviso de apoyo",
                onClick = onDismiss,
                size = GlassTokens.Size.RoundButtonSmall,
                elevation = GlassElevation.Flat,
            )
        }
    }
}
