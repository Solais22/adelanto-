package com.amaranto.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.amaranto.core.designsystem.components.GlassCard
import com.amaranto.core.designsystem.components.GlassScaffold
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.core.designsystem.tokens.GlassTokens

/** Secciones de Ajustes cuyo contenido pertenece a etapas posteriores. */
enum class PendingSection(val title: String, val message: String) {
    Saving(
        "Guardado y archivos",
        "Tus documentos se guardan solos en este teléfono mientras escribes. Los que mandas a " +
            "la papelera se borran a los 30 días. Puedes abrir archivos de Word y guardar tus " +
            "documentos como Word. El formato PDF llega en una próxima entrega.",
    ),
    Backup(
        "Copia de seguridad",
        "La copia de seguridad y la restauración llegan en una etapa posterior.",
    ),
    Logs(
        "Registros",
        "El registro de actividad y errores llega en una etapa posterior.",
    ),
}

private val PendingSection.icon: ImageVector
    get() = when (this) {
        PendingSection.Saving -> AmarantoIcons.Save
        PendingSection.Backup -> AmarantoIcons.Cloud
        PendingSection.Logs -> AmarantoIcons.Logs
    }

@Composable
fun StageNoticeScreen(section: PendingSection, onBack: () -> Unit) {
    GlassScaffold(
        title = section.title,
        navigationIcon = { BackButton(onBack) },
    ) {
        item(key = "aviso") {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(GlassTokens.Space.M)) {
                    Icon(section.icon, contentDescription = null)
                    Text(section.message, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}
