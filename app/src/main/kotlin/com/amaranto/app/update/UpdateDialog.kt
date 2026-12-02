package com.amaranto.app.update

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import com.amaranto.core.designsystem.components.GlassButton
import com.amaranto.core.designsystem.components.GlassDialog
import com.amaranto.core.designsystem.components.GlassDivider
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.data.update.UpdateOffer

/** Conserva lo último que se mostró mientras el recuadro se cierra. */
private class LastOffer {
    var offer: UpdateOffer? = null
    var current: String = ""
}

/** El recuadro de «Nueva versión encontrada». */
@Composable
internal fun UpdateDialog(
    state: UpdateUiState,
    onInstall: () -> Unit,
    onSkip: () -> Unit,
    onLater: () -> Unit,
) {
    val palette = LocalGlassPalette.current
    val memory = remember { LastOffer() }
    if (state.offer != null) {
        memory.offer = state.offer
        memory.current = state.currentVersion
    }
    val offer = memory.offer
    val downloading = state.progress != null

    GlassDialog(
        visible = state.offer != null,
        title = "Nueva versión encontrada",
        onDismiss = onLater,
        dismissible = !downloading,
    ) {
        Box(
            modifier = Modifier
                .size(GlassTokens.Size.DialogIcon)
                .clip(CircleShape)
                .background(palette.accent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = AmarantoIcons.Download,
                contentDescription = null,
                modifier = Modifier.size(GlassTokens.Size.IconLarge),
                tint = palette.onAccent,
            )
        }
        Text(
            text = "Nueva versión encontrada",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = buildAnnotatedString {
                append("De la versión ")
                withStyle(
                    SpanStyle(color = palette.contentTertiary, textDecoration = TextDecoration.LineThrough),
                ) { append(memory.current) }
                append("  →  ")
                withStyle(SpanStyle(color = palette.accent, fontWeight = FontWeight.Bold)) {
                    append(offer?.version.orEmpty())
                }
            },
            style = MaterialTheme.typography.bodyLarge,
            color = palette.contentSecondary,
            textAlign = TextAlign.Center,
        )
        GlassDivider()
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(GlassTokens.Space.S),
        ) {
            Text(
                text = "Cambios en esta versión:",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            val changes = offer?.changes.orEmpty().ifEmpty { listOf("Mejoras y corrección de errores") }
            changes.forEach { change ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.S),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(GlassTokens.Size.DialogBullet)
                            .background(palette.accent, CircleShape),
                    )
                    Text(
                        text = change,
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.contentSecondary,
                    )
                }
            }
        }
        if (downloading) {
            Text(
                text = "Descargando…",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.contentSecondary,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            LinearProgressIndicator(
                progress = { state.progress ?: 0f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(GlassTokens.Size.DialogProgress)
                    .clip(CircleShape),
                color = palette.accent,
                trackColor = palette.divider,
            )
        } else {
            state.message?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.accent,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            GlassButton(label = "Instalar", onClick = onInstall, primary = true)
            Row(horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.S)) {
                GlassButton(label = "No instalar", onClick = onSkip, modifier = Modifier.weight(1f))
                GlassButton(label = "Instalar más tarde", onClick = onLater, modifier = Modifier.weight(1f))
            }
        }
        Text(
            text = "Se descarga desde GitHub Releases",
            style = MaterialTheme.typography.bodySmall,
            color = palette.contentTertiary,
        )
    }
}
