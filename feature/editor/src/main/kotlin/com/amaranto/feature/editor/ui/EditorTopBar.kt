package com.amaranto.feature.editor.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.amaranto.core.designsystem.components.GlassIconButton
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.tokens.GlassTokens

/**
 * El diseño final dirá "Guardado automático"; hasta que se guarde en el teléfono (etapa 2.4)
 * se dice lo que de verdad ocurre.
 */
private const val StorageStatus = "Se conserva hasta cerrar la app"

/** Barra superior: atrás, nombre del documento y más opciones. */
@Composable
fun EditorTopBar(title: String, onBack: () -> Unit, onMore: () -> Unit) {
    val palette = LocalGlassPalette.current
    Row(
        modifier = Modifier
            .widthIn(max = GlassTokens.Size.MaxContentWidth)
            .fillMaxWidth()
            .padding(horizontal = GlassTokens.Space.M, vertical = GlassTokens.Space.S),
        horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.S),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlassIconButton(AmarantoIcons.Back, "Atrás", onClick = onBack)
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = palette.content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = StorageStatus,
                style = MaterialTheme.typography.bodySmall,
                color = palette.contentSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        GlassIconButton(AmarantoIcons.More, "Más opciones", onClick = onMore)
    }
}
