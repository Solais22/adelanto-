package com.amaranto.feature.editor.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import com.amaranto.core.designsystem.glass.GlassElevation
import com.amaranto.core.designsystem.glass.glass
import com.amaranto.core.designsystem.motion.fadeSpec
import com.amaranto.core.designsystem.motion.motionSpring
import com.amaranto.core.designsystem.motion.pressClickable
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.theme.LocalGlassSettings
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.core.designsystem.tokens.MotionTokens
import com.amaranto.core.engine.input.PlainClipboard
import com.amaranto.core.layout.DocumentLayout
import com.amaranto.feature.editor.canvas.CanvasContext
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Menú flotante de vidrio junto a la selección: encima de ella si cabe y, si no, debajo.
 * Sigue a la hoja cuando se desplaza.
 */
@Composable
fun ContextMenu(
    context: CanvasContext,
    bounds: EditorBounds,
    layout: State<DocumentLayout?>,
    revision: () -> Int,
    clipboard: PlainClipboard,
    onFormat: () -> Unit,
) {
    val settings = LocalGlassSettings.current
    val hasSelection by remember(context) {
        derivedStateOf {
            revision()
            !context.session.state.selection.isCollapsed
        }
    }

    Layout(
        modifier = Modifier.fillMaxSize(),
        content = {
            AnimatedVisibility(
                visible = context.ui.menuVisible && context.ui.drag == null,
                enter = fadeIn(settings.fadeSpec()) +
                    scaleIn(settings.motionSpring(), initialScale = MotionTokens.PressScale),
                exit = fadeOut(settings.fadeSpec()),
            ) {
                MenuRow(context, hasSelection, clipboard, onFormat)
            }
        },
    ) { measurables, constraints ->
        val margin = GlassTokens.Space.S.roundToPx()
        val gap = GlassTokens.Editor.MenuGap.roundToPx()
        // Hay una asa encima del final de la selección y otra debajo del principio.
        val handles = (GlassTokens.Editor.HandleRadius * 2).roundToPx()
        val child = Constraints(maxWidth = max(0, constraints.maxWidth - 2 * margin))
        val placeables = measurables.map { it.measure(child) }
        layout(constraints.maxWidth, constraints.maxHeight) {
            // Estas lecturas, hechas al colocar, mueven el menú sin volver a medirlo.
            revision()
            if (layout.value == null) return@layout
            val area = bounds.canvasInRoot()
            val anchor = selectionAnchor(context, area) ?: return@layout
            for (placeable in placeables) {
                val x = (anchor.center.x - placeable.width / 2f).roundToInt()
                    .coerceIn(margin, max(margin, constraints.maxWidth - placeable.width - margin))
                var y = anchor.top.roundToInt() - handles - gap - placeable.height
                if (y < area.top) y = anchor.bottom.roundToInt() + handles + gap
                val lowest = max(area.top.roundToInt(), area.bottom.roundToInt() - placeable.height)
                placeable.place(x, y.coerceIn(area.top.roundToInt(), lowest))
            }
        }
    }
}

/** Zona de la selección dentro de la parte visible de la hoja, en coordenadas de la pantalla. */
private fun selectionAnchor(context: CanvasContext, area: Rect): Rect? {
    val selection = context.session.state.selection
    val start = context.caretOnScreen(selection.start) ?: return null
    val end = context.caretOnScreen(selection.end) ?: return null
    val sameLine = abs(start.first.y - end.first.y) < 1f
    val middle = if (sameLine) (start.first.x + end.first.x) / 2f else area.width / 2f
    val top = min(start.first.y, end.first.y).coerceIn(0f, area.height)
    val bottom = max(start.second.y, end.second.y).coerceIn(0f, area.height)
    val x = area.left + middle
    return Rect(x, area.top + top, x, area.top + bottom)
}

@Composable
private fun MenuRow(
    context: CanvasContext,
    hasSelection: Boolean,
    clipboard: PlainClipboard,
    onFormat: () -> Unit,
) {
    val palette = LocalGlassPalette.current
    val session = context.session
    val ui = context.ui
    fun close(action: () -> Unit): () -> Unit = {
        action()
        ui.menuVisible = false
    }
    // Seleccionar deja el menú abierto para actuar sobre lo seleccionado.
    fun keep(command: String): () -> Unit = {
        session.execute(command)
        ui.caretHandle = false
        ui.menuVisible = true
    }

    Row(
        modifier = Modifier
            .semantics { paneTitle = "Menú de selección" }
            // Casi opaco: debajo está la hoja blanca y el texto debe leerse bien.
            .glass(
                shape = CircleShape,
                elevation = GlassElevation.Floating,
                tint = palette.sheet.copy(alpha = GlassTokens.Alpha.SheetTint),
            )
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = GlassTokens.Space.Xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (hasSelection) {
            MenuItem("Cortar", close { session.cut(clipboard) })
            MenuItem("Copiar", close { session.copy(clipboard) })
            MenuItem("Pegar", close { session.paste(clipboard) })
            MenuItem("Formato…", onFormat)
            MenuItem("Todo", keep("select.all"), description = "Seleccionar todo")
        } else {
            MenuItem("Pegar", close { session.paste(clipboard) })
            MenuItem("Seleccionar", keep("select.word"), description = "Seleccionar palabra")
            MenuItem("Todo", keep("select.all"), description = "Seleccionar todo")
        }
    }
}

@Composable
private fun MenuItem(label: String, onClick: () -> Unit, description: String? = null) {
    Box(
        modifier = Modifier
            .pressClickable(onClick = onClick)
            .semantics { if (description != null) contentDescription = description }
            .heightIn(min = GlassTokens.Size.Touch)
            .padding(horizontal = GlassTokens.Space.M),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = LocalGlassPalette.current.content,
            maxLines = 1,
        )
    }
}
