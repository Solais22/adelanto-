package com.amaranto.feature.editor.ui.ribbon

import androidx.compose.runtime.Composable
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.core.engine.command.CommandArgs
import com.amaranto.core.engine.input.EditorSession
import com.amaranto.core.engine.paragraph.SpecialIndent
import com.amaranto.core.model.style.FontSizes
import com.amaranto.core.model.style.StyleType
import com.amaranto.feature.editor.ui.BarButton
import com.amaranto.feature.editor.ui.CommandButton
import com.amaranto.feature.editor.ui.EditorHost
import kotlin.math.roundToInt

/** Interlineados que se ofrecen, con 240 como sencillo. */
private val LineSpacings = listOf(
    240 to "1,0",
    259 to "1,08",
    276 to "1,15",
    360 to "1,5",
    480 to "2,0",
    600 to "2,5",
    720 to "3,0",
)

/** Seis puntos, en twips: el paso del espacio antes y después de un párrafo. */
private const val SpaceStep = 120
private const val MaxSpace = 31680
private const val TwipsPerPoint = 20f

/** El menor tamaño de letra de la selección, en medios puntos. */
private fun EditorSession.fontSize(): Int? = editor.registry.require("format.fontSize")
    .values(state)
    .mapNotNull { it.toIntOrNull() }
    .minOrNull()

/** Puntos de una medida en twips: "6 pt"; "–" si la selección mezcla varias. */
internal fun pointsText(twips: String?): String {
    val value = twips?.toIntOrNull() ?: return "–"
    val points = value / TwipsPerPoint
    val text = if (points == points.roundToInt().toFloat()) {
        "${points.roundToInt()}"
    } else {
        points.toString().replace('.', ',')
    }
    return "$text pt"
}

@Composable
internal fun HomeTab(host: EditorHost) {
    FontRow(host)
    CharacterRow(host)
    ParagraphRow(host)
    StyleRow(host)
    RibbonSection("Cambiar mayúsculas") {
        RibbonRow {
            ActionPill(host, "format.uppercase", "MAYÚSCULAS")
            ActionPill(host, "format.lowercase", "minúsculas")
            ActionPill(host, "format.capitalize", "Cada Palabra")
        }
    }
    LineSpacingSection(host)
    SpacingSection(host)
    SpecialIndentSection(host)
    RibbonRow {
        RibbonPill(
            "Buscar y reemplazar",
            onClick = { host.ui.openFind(replace = true) },
            icon = AmarantoIcons.Search,
        )
    }
}

/** Una píldora que ejecuta un comando sin argumentos. */
@Composable
internal fun ActionPill(host: EditorHost, command: String, label: String) {
    val state = host.state(command)
    RibbonPill(label, onClick = { host.run(command) }, enabled = state.enabled)
}

@Composable
private fun FontRow(host: EditorHost) {
    val session = host.session
    val family = host.state("format.fontFamily").value
    val size = host.state("format.fontSize").value?.toIntOrNull()
    val color = host.state("format.color").value?.toIntOrNull()
    val highlight = host.state("format.highlight").value?.toIntOrNull()
    fun step(direction: Int) {
        val current = session.fontSize() ?: return
        host.run("format.fontSize", CommandArgs.Number(FontSizes.step(current, direction)))
    }
    RibbonRow {
        CommandButton(session, host.revision, "edit.undo", AmarantoIcons.Undo, "Deshacer", toggles = false)
        CommandButton(session, host.revision, "edit.redo", AmarantoIcons.Redo, "Rehacer", toggles = false)
        RibbonDivider()
        RibbonPill(
            label = family ?: "Varias",
            onClick = { host.ui.ribbon.show(RibbonPage.FONT) },
            trailing = AmarantoIcons.ChevronDown,
            description = "Fuente: ${family ?: "varias"}",
        )
        Stepper(
            name = "tamaño de letra",
            value = size?.let(FontSizes::text) ?: "–",
            onLess = { step(-1) },
            onMore = { step(1) },
        )
        ColorButton(
            AmarantoIcons.TextColor,
            "Color de letra",
            current = color,
            onClick = { host.ui.ribbon.show(RibbonPage.TEXT_COLOR) },
        )
        ColorButton(
            AmarantoIcons.Highlighter,
            "Resaltado",
            current = highlight,
            onClick = { host.ui.ribbon.show(RibbonPage.HIGHLIGHT) },
        )
    }
}

@Composable
private fun CharacterRow(host: EditorHost) {
    val session = host.session
    val revision = host.revision
    RibbonRow {
        CommandButton(session, revision, "format.bold", AmarantoIcons.Bold, "Negrita")
        CommandButton(session, revision, "format.italic", AmarantoIcons.Italic, "Cursiva")
        CommandButton(session, revision, "format.underline", AmarantoIcons.Underline, "Subrayado")
        CommandButton(session, revision, "format.strikethrough", AmarantoIcons.Strikethrough, "Tachado")
        CommandButton(session, revision, "format.superscript", AmarantoIcons.Superscript, "Superíndice")
        CommandButton(session, revision, "format.subscript", AmarantoIcons.Subscript, "Subíndice")
        RibbonDivider()
        CommandButton(
            session, revision, "format.copy", AmarantoIcons.FormatCopy, "Copiar formato", toggles = false,
        )
        CommandButton(
            session, revision, "format.paste", AmarantoIcons.FormatPaste, "Pegar formato", toggles = false,
        )
        CommandButton(
            session, revision, "format.clear", AmarantoIcons.FormatClear, "Borrar formato", toggles = false,
        )
    }
}

@Composable
private fun ParagraphRow(host: EditorHost) {
    val session = host.session
    val revision = host.revision
    RibbonRow {
        CommandButton(session, revision, "para.alignLeft", AmarantoIcons.AlignStart, "Alinear a la izquierda")
        CommandButton(session, revision, "para.alignCenter", AmarantoIcons.AlignCenter, "Centrar")
        CommandButton(session, revision, "para.alignRight", AmarantoIcons.AlignEnd, "Alinear a la derecha")
        CommandButton(session, revision, "para.justify", AmarantoIcons.Justify, "Justificar")
        RibbonDivider()
        CommandButton(session, revision, "para.bullets", AmarantoIcons.BulletList, "Viñetas")
        CommandButton(session, revision, "para.numbering", AmarantoIcons.NumberedList, "Numeración")
        CommandButton(session, revision, "para.letters", AmarantoIcons.LetterList, "Lista con letras")
        CommandButton(
            session, revision, "para.restartNumbering", AmarantoIcons.Restart, "Reiniciar numeración",
            toggles = false,
        )
        RibbonDivider()
        CommandButton(
            session, revision, "para.indentDecrease", AmarantoIcons.IndentDecrease, "Disminuir sangría",
            toggles = false,
        )
        CommandButton(
            session, revision, "para.indentIncrease", AmarantoIcons.IndentIncrease, "Aumentar sangría",
            toggles = false,
        )
    }
}

@Composable
private fun StyleRow(host: EditorHost) {
    val current = host.state("style.apply").value
    val styles = host.observe {
        state.document.styles.styles.values
            .filter { it.type == StyleType.PARAGRAPH }
            .map { it.id to it.name }
    }
    RibbonSection("Estilos") {
        RibbonRow {
            styles.forEach { (id, name) ->
                RibbonPill(
                    label = name,
                    onClick = { host.run("style.apply", CommandArgs.Text(id)) },
                    selected = id == current,
                )
            }
        }
    }
}

@Composable
private fun LineSpacingSection(host: EditorHost) {
    val current = host.state("para.lineSpacing").value?.toIntOrNull()
    RibbonSection("Interlineado") {
        RibbonRow {
            LineSpacings.forEach { (value, label) ->
                RibbonPill(
                    label = label,
                    onClick = { host.run("para.lineSpacing", CommandArgs.Number(value)) },
                    selected = value == current,
                    description = "Interlineado $label",
                )
            }
        }
    }
}

/** Espacio antes y después del párrafo, de seis en seis puntos. */
@Composable
internal fun SpacingSection(host: EditorHost) {
    val before = host.state("para.spaceBefore").value
    val after = host.state("para.spaceAfter").value
    fun change(command: String, current: String?, direction: Int) {
        val next = ((current?.toIntOrNull() ?: 0) + direction * SpaceStep).coerceIn(0, MaxSpace)
        host.run(command, CommandArgs.Number(next))
    }
    RibbonSection("Espacio antes y después del párrafo") {
        RibbonRow {
            Stepper(
                name = "espacio antes",
                value = pointsText(before),
                onLess = { change("para.spaceBefore", before, -1) },
                onMore = { change("para.spaceBefore", before, 1) },
            )
            RibbonDivider()
            Stepper(
                name = "espacio después",
                value = pointsText(after),
                onLess = { change("para.spaceAfter", after, -1) },
                onMore = { change("para.spaceAfter", after, 1) },
            )
        }
    }
}

@Composable
private fun SpecialIndentSection(host: EditorHost) {
    val state = host.state("para.specialIndent")
    RibbonSection("Sangría especial") {
        RibbonRow {
            listOf(
                SpecialIndent.NONE to "Ninguna",
                SpecialIndent.FIRST_LINE to "Primera línea",
                SpecialIndent.HANGING to "Francesa",
            ).forEach { (kind, label) ->
                RibbonPill(
                    label = label,
                    onClick = { host.run("para.specialIndent", CommandArgs.Text(kind.name)) },
                    selected = state.value == kind.name,
                    enabled = state.enabled,
                )
            }
        }
    }
}
