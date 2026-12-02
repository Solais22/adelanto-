package com.amaranto.app.update

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.amaranto.core.designsystem.components.GlassCard
import com.amaranto.core.designsystem.components.GlassScaffold
import com.amaranto.core.designsystem.components.SheetAction
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.data.update.ReleaseNote
import com.amaranto.feature.settings.BackButton

/** «Novedades»: lo que trajo cada versión publicada en GitHub, la más nueva primero. */
@Composable
internal fun WhatsNewScreen(
    state: UpdateUiState,
    onLoad: () -> Unit,
    onCheck: () -> Unit,
    onBack: () -> Unit,
) {
    val palette = LocalGlassPalette.current
    LaunchedEffect(Unit) { onLoad() }

    GlassScaffold(
        title = "Novedades",
        navigationIcon = { BackButton(onBack) },
    ) {
        item(key = "buscar") {
            SheetAction(
                icon = AmarantoIcons.Download,
                label = if (state.checking) "Buscando…" else "Buscar actualizaciones",
                onClick = onCheck,
            )
        }
        state.checkMessage?.let { message ->
            item(key = "resultado") {
                Text(message, style = MaterialTheme.typography.bodyMedium, color = palette.accent)
            }
        }
        item(key = "actual") {
            Text(
                text = "Tienes la versión ${state.currentVersion}",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.contentSecondary,
            )
        }
        if (state.notes.isEmpty()) {
            item(key = "vacio") {
                GlassCard(Modifier.fillMaxWidth()) {
                    Text(
                        text = when {
                            state.notesLoading -> "Cargando las novedades…"
                            state.notesFailed -> "No se pudieron cargar las novedades. Revisa tu conexión"
                            else -> "Todavía no hay versiones publicadas"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
        state.notes.forEach { note ->
            item(key = note.version) { NoteCard(note, isCurrent = note.version == state.currentVersion) }
        }
    }
}

@Composable
private fun NoteCard(note: ReleaseNote, isCurrent: Boolean) {
    val palette = LocalGlassPalette.current
    GlassCard(Modifier.fillMaxWidth()) {
        Text(
            text = "Versión ${note.version}" + if (isCurrent) " · la tuya" else "",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        val subtitle = listOf(note.title, note.date).filter { it.isNotEmpty() }.joinToString(" · ")
        if (subtitle.isNotEmpty()) {
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.contentSecondary)
        }
        note.changes.forEach { change ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.S),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    Modifier
                        .size(GlassTokens.Size.DialogBullet)
                        .background(palette.accent, CircleShape),
                )
                Text(change, style = MaterialTheme.typography.bodyMedium, color = palette.contentSecondary)
            }
        }
    }
}
