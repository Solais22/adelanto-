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
        "El guardado automático y la elección de formatos llegan en una etapa posterior. " +
            "Por ahora los documentos son de ejemplo y se pierden al cerrar la app.",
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
