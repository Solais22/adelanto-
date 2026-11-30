package com.amaranto.feature.editor.ui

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
private const val StorageStatus = "Sin guardar"

/**
 * Barra superior: atrás, nombre del documento, buscar, ajustar al ancho, deshacer y más. Con
 * [compact] (teclado abierto) se encoge para dejarle alto a la hoja.
 */
@Composable
fun EditorTopBar(title: String, host: EditorHost, compact: Boolean, onBack: () -> Unit, onMore: () -> Unit) {
    val palette = LocalGlassPalette.current
    Row(
        modifier = Modifier
            .widthIn(max = GlassTokens.Size.MaxContentWidth)
            .fillMaxWidth()
            .padding(
                horizontal = GlassTokens.Space.Xs,
                vertical = if (compact) GlassTokens.Space.Xxs else GlassTokens.Space.S,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlassIconButton(AmarantoIcons.Back, "Atrás", onClick = onBack, size = GlassTokens.Size.RoundButtonSmall)
        Column(
            Modifier
                .weight(1f)
                .padding(horizontal = GlassTokens.Space.Xs),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
            if (!compact) {
                Text(
                    text = StorageStatus,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.contentSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        BarButton(AmarantoIcons.Search, "Buscar", onClick = { host.ui.openFind() })
        BarButton(AmarantoIcons.FitWidth, "Ajustar al ancho", onClick = host.context.viewport::fitWidth)
        CommandButton(
            host.session, host.revision, "edit.undo", AmarantoIcons.Undo, "Deshacer", toggles = false,
        )
        BarButton(AmarantoIcons.More, "Más opciones", onClick = onMore)
    }
}
