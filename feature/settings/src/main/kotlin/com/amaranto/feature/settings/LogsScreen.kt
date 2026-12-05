package com.amaranto.feature.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.amaranto.core.designsystem.components.GlassCard
import com.amaranto.core.designsystem.components.GlassScaffold
import com.amaranto.core.designsystem.components.SheetAction
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.core.model.log.AppLog
import com.amaranto.core.model.log.LogEntry
import com.amaranto.core.model.log.LogLevel

/** Qué anotaciones se ven. */
private enum class LogFilter(val label: String, val keeps: (LogEntry) -> Boolean) {
    All("Todo", { true }),
    Problems("Avisos y errores", { it.level >= LogLevel.WARN }),
    Errors("Solo errores", { it.level == LogLevel.ERROR }),
}

/** Lo más que se manda al compartir: los mensajes de correo y chat no admiten textos enormes. */
private const val ShareLimit = 60_000

/** Registro de actividad y errores, con copiar, compartir y borrar. */
@Composable
fun LogsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var revision by remember { mutableIntStateOf(0) }
    DisposableEffect(Unit) {
        val stop = AppLog.listen { revision++ }
        onDispose(stop)
    }
    var filterName by rememberSaveable { mutableStateOf(LogFilter.All.name) }
    val filter = LogFilter.valueOf(filterName)
    val entries by remember(filter) {
        derivedStateOf {
            revision
            AppLog.snapshot().filter(filter.keeps)
        }
    }
    val palette = LocalGlassPalette.current
    var notice by remember { mutableStateOf<String?>(null) }

    GlassScaffold(
        title = "Registros",
        navigationIcon = { BackButton(onBack) },
    ) {
        item(key = "explicacion") {
            Text(
                text = "Aquí se anota lo que hace la app y sus errores, para que puedas mandarlo cuando algo " +
                    "falle. No se guarda el contenido de tus documentos.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.contentSecondary,
            )
        }
        item(key = "acciones") {
            Column(verticalArrangement = Arrangement.spacedBy(GlassTokens.Space.Xs)) {
                SheetAction(AmarantoIcons.Share, "Compartir el registro", onClick = { share(context, shareText(context)) })
                SheetAction(
                    AmarantoIcons.Copy,
                    "Copiar el registro",
                    onClick = {
                        copy(context, shareText(context))
                        notice = "Registro copiado"
                    },
                )
                SheetAction(
                    AmarantoIcons.Trash,
                    "Borrar el registro",
                    onClick = {
                        AppLog.clear()
                        notice = "Registro borrado"
                    },
                )
            }
        }
        notice?.let { text ->
            item(key = "aviso") { Text(text, style = MaterialTheme.typography.bodyMedium, color = palette.contentSecondary) }
        }
        item(key = "filtros") {
            Column(verticalArrangement = Arrangement.spacedBy(GlassTokens.Space.Xs)) {
                LogFilter.entries.forEach { option ->
                    SheetAction(
                        icon = AmarantoIcons.Logs,
                        label = option.label,
                        selected = option == filter,
                        onClick = { filterName = option.name },
                    )
                }
            }
        }
        if (entries.isEmpty()) {
            item(key = "vacio") {
                Text("No hay anotaciones con este filtro.", style = MaterialTheme.typography.bodyMedium, color = palette.contentSecondary)
            }
        }
        // Lo más nuevo arriba, y un tope para que la lista no se haga pesada.
        items(entries.asReversed().take(VisibleLimit), key = { "${it.time}-${it.tag}-${it.message.hashCode()}" }) { entry ->
            GlassCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "${AppLog.format(entry).substringBefore(entry.tag + ":").trim()} · ${entry.tag}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (entry.level == LogLevel.ERROR) MaterialTheme.colorScheme.error else palette.contentSecondary,
                    )
                    Text(
                        text = entry.message,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontSize = 12.sp),
                    )
                }
            }
        }
    }
}

private const val VisibleLimit = 300

/** Encabezado con la versión y el teléfono, y las últimas anotaciones. */
private fun shareText(context: Context): String {
    val version = runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull()
    val header = "Registro de Amaranto $version · Android ${android.os.Build.VERSION.RELEASE} · ${android.os.Build.MODEL}\n\n"
    return header + AppLog.render(AppLog.snapshot()).takeLast(ShareLimit)
}

private fun share(context: Context, text: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Registro de Amaranto")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(send, "Compartir el registro").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

private fun copy(context: Context, text: String) {
    val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    manager.setPrimaryClip(ClipData.newPlainText("Registro de Amaranto", text))
}
