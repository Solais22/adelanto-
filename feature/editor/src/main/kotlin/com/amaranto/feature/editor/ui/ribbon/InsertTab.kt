package com.amaranto.feature.editor.ui.ribbon

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.core.designsystem.motion.pressClickable
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.core.engine.command.CommandArgs
import com.amaranto.core.engine.layout.pageSetup
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import com.amaranto.core.engine.insert.linkUnderCaret
import com.amaranto.core.engine.command.ToggleState
import com.amaranto.core.model.block.Border
import com.amaranto.core.model.block.BorderStyle
import com.amaranto.core.model.block.TableAlignment
import com.amaranto.core.model.style.Alignment
import com.amaranto.core.model.block.VerticalAlign
import com.amaranto.core.model.edit.BorderPreset
import com.amaranto.core.model.edit.TableStyle
import com.amaranto.feature.editor.ui.CommandButton
import com.amaranto.feature.editor.ui.EditorDialog
import com.amaranto.feature.editor.ui.EditorHost

private val TableRows = 1..20

/** Más columnas no caben con comodidad en una hoja vista en el teléfono. */
private val TableColumns = 1..8

/** Lo que se puede elegir de un toque; lo que pase de aquí, con los botones de más y menos. */
private const val GridRows = 4
private const val GridColumns = 7

@Composable
internal fun InsertTab(host: EditorHost) {
    // Las herramientas de tabla solo aparecen con el cursor dentro de una, y entonces van
    // primero: es lo que se viene a buscar.
    if (host.state("table.delete").enabled) TableToolsSection(host)
    // Con una imagen seleccionada, sus herramientas van primero.
    if (host.state("image.rotate").enabled) ImageToolsSection(host)
    TableSection(host)
    RibbonSection("Imagen") {
        RibbonRow {
            RibbonPill(
                "Desde la galería",
                onClick = host.ui.pickImage,
                icon = AmarantoIcons.Image,
                description = "Insertar una imagen de la galería",
            )
        }
    }
    LinkSection(host)
    RibbonSection("Referencias") {
        RibbonRow {
            val toc = host.state("references.insertToc")
            RibbonPill(
                "Índice",
                onClick = { host.run("references.insertToc") },
                enabled = toc.enabled,
                description = "Insertar un índice con los títulos del documento, o regenerar el que ya existe",
            )
            val update = host.state("references.updateToc")
            RibbonPill(
                "Actualizar índice",
                onClick = { host.run("references.updateToc") },
                enabled = update.enabled,
            )
        }
        RibbonRow {
            val caption = host.state("references.caption")
            RibbonPill(
                "Leyenda de figura",
                onClick = { host.run("references.caption", CommandArgs.Text("Figura")) },
                enabled = caption.enabled,
                description = "Añadir «Figura N» bajo la imagen o el párrafo actual",
            )
            RibbonPill(
                "Leyenda de tabla",
                onClick = { host.run("references.caption", CommandArgs.Text("Tabla")) },
                enabled = caption.enabled,
                description = "Añadir «Tabla N» sobre la tabla actual",
            )
        }
    }
    ShapesSection(host)
    TextBoxFormatSection(host)
    RibbonSection("Objetos") {
        RibbonRow {
            val box = host.state("insert.textBox")
            RibbonPill(
                "Cuadro de texto",
                onClick = { host.run("insert.textBox") },
                enabled = box.enabled,
                description = "Un recuadro con borde y fondo donde escribir aparte del texto",
            )
            RibbonPill(
                "Nota al final",
                onClick = { host.ui.dialog = EditorDialog.NOTE },
                enabled = host.state("references.endnote").enabled,
                description = "Poner un número en el texto y la nota numerada al final del documento",
            )
        }
    }
    RibbonSection("Páginas") {
        RibbonRow {
            val pageBreak = host.state("insert.pageBreak")
            RibbonPill(
                "Salto de página",
                onClick = { host.run("insert.pageBreak") },
                icon = AmarantoIcons.PageBreak,
                enabled = pageBreak.enabled,
            )
            val blank = host.state("insert.blankPage")
            RibbonPill(
                "Página en blanco",
                onClick = { host.run("insert.blankPage") },
                icon = AmarantoIcons.BlankPage,
                enabled = blank.enabled,
            )
            val section = host.state("layout.sectionBreak")
            RibbonPill(
                "Salto de sección",
                onClick = { host.run("layout.sectionBreak") },
                icon = AmarantoIcons.PageBreak,
                enabled = section.enabled,
                description = "Empieza una sección en página nueva, con su propia orientación y márgenes",
            )
            val remove = host.state("layout.removeSectionBreak")
            RibbonPill(
                "Quitar salto de sección",
                onClick = { host.run("layout.removeSectionBreak") },
                enabled = remove.enabled,
            )
        }
    }
    RibbonSection("Encabezado y pie") {
        RibbonRow {
            RibbonPill(
                "Editar",
                onClick = { host.ui.dialog = EditorDialog.HEADER_FOOTER },
                icon = AmarantoIcons.Header,
                description = "Editar encabezado y pie de página",
            )
            RibbonPill(
                "Número de página",
                onClick = { host.run("layout.pageNumbers") },
                icon = AmarantoIcons.PageNumber,
                selected = host.state("layout.pageNumbers").toggle == ToggleState.ON,
            )
        }
    }
    RibbonSection("Texto") {
        RibbonRow {
            RibbonPill(
                "Símbolo",
                onClick = { host.ui.ribbon.show(RibbonPage.SYMBOLS) },
                icon = AmarantoIcons.Symbol,
            )
            RibbonPill(
                "Fecha y hora",
                onClick = { host.ui.ribbon.show(RibbonPage.DATE) },
                icon = AmarantoIcons.Calendar,
            )
        }
    }
}

@Composable
private fun TableSection(host: EditorHost) {
    val ribbon = host.ui.ribbon
    val state = host.state("insert.table")
    RibbonSection("Tabla · ${ribbon.tableColumns} × ${ribbon.tableRows}") {
        TableGrid(ribbon)
        // El botón va junto a la cuadrícula para que se vea sin desplazar el panel.
        RibbonRow {
            RibbonPill(
                "Insertar tabla",
                onClick = {
                    host.run("insert.table", CommandArgs.TableSize(ribbon.tableRows, ribbon.tableColumns))
                },
                icon = AmarantoIcons.Table,
                enabled = state.enabled,
            )
        }
        RibbonRow {
            Stepper(
                name = "filas",
                value = "${ribbon.tableRows} filas",
                onLess = { ribbon.tableRows = (ribbon.tableRows - 1).coerceIn(TableRows) },
                onMore = { ribbon.tableRows = (ribbon.tableRows + 1).coerceIn(TableRows) },
            )
            RibbonDivider()
            Stepper(
                name = "columnas",
                value = "${ribbon.tableColumns} col.",
                onLess = { ribbon.tableColumns = (ribbon.tableColumns - 1).coerceIn(TableColumns) },
                onMore = { ribbon.tableColumns = (ribbon.tableColumns + 1).coerceIn(TableColumns) },
            )
        }
    }
}

/**
 * Cuadrícula para elegir el tamaño: tocar una casilla marca desde la esquina hasta ella. Los
 * lectores de pantalla la pasan por alto y usan los botones de filas y columnas.
 */
@Composable
private fun TableGrid(ribbon: RibbonState) {
    val palette = LocalGlassPalette.current
    val shape = RoundedCornerShape(GlassTokens.Editor.TableCellCorner)
    Column(
        modifier = Modifier
            .padding(horizontal = GlassTokens.Space.S)
            .clearAndSetSemantics { },
        verticalArrangement = Arrangement.spacedBy(GlassTokens.Space.Xs),
    ) {
        repeat(GridRows) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.Xs)) {
                repeat(GridColumns) { column ->
                    val chosen = row < ribbon.tableRows && column < ribbon.tableColumns
                    Box(
                        Modifier
                            .pressClickable(
                                onClick = {
                                    ribbon.tableRows = row + 1
                                    ribbon.tableColumns = column + 1
                                },
                            )
                            .size(GlassTokens.Editor.TableCell)
                            .background(
                                if (chosen) {
                                    palette.accent
                                } else {
                                    GlassTokens.Colors.GlassWhite.copy(alpha = GlassTokens.Alpha.FaintChip)
                                },
                                shape,
                            )
                            .border(GlassTokens.Stroke.Hairline, palette.divider, shape),
                    )
                }
            }
        }
    }
}

/** Lo que se hace con la tabla donde está el cursor. */
@Composable
private fun TableToolsSection(host: EditorHost) {
    RibbonSection("Filas y columnas") {
        RibbonRow {
            TableButton(host, "table.insertRowAbove", AmarantoIcons.TableRowAbove, "Insertar fila encima")
            TableButton(host, "table.insertRowBelow", AmarantoIcons.TableRowBelow, "Insertar fila debajo")
            TableButton(
                host,
                "table.insertColumnLeft",
                AmarantoIcons.TableColumnLeft,
                "Insertar columna a la izquierda",
            )
            TableButton(
                host,
                "table.insertColumnRight",
                AmarantoIcons.TableColumnRight,
                "Insertar columna a la derecha",
            )
        }
        RibbonRow {
            TableButton(host, "table.deleteRow", AmarantoIcons.TableDeleteRow, "Eliminar fila")
            TableButton(host, "table.deleteColumn", AmarantoIcons.TableDeleteColumn, "Eliminar columna")
            TableButton(host, "table.delete", AmarantoIcons.Trash, "Eliminar tabla")
            RibbonDivider()
            TableButton(host, "table.mergeCells", AmarantoIcons.MergeCells, "Combinar celdas")
            TableButton(host, "table.splitCell", AmarantoIcons.SplitCell, "Dividir celda")
        }
    }
    RibbonSection("Tamaño · arrastra los puntos de la tabla") {
        RibbonRow {
            RibbonPill(
                "Ajustar al contenido",
                onClick = {
                    val shape = host.context.autofitShape()
                    if (shape == null || !host.run("table.resize", shape)) {
                        host.ui.notify("La tabla ya está ajustada a su contenido")
                    }
                },
            )
            ActionPill(host, "table.fitPage", "Ajustar a la página")
        }
        RibbonRow {
            ActionPill(host, "table.distributeColumns", "Igualar columnas")
            RibbonPill(
                "Igualar filas",
                onClick = {
                    val shape = host.context.evenRowsShape()
                    if (shape == null || !host.run("table.resize", shape)) {
                        host.ui.notify("Las filas ya miden lo mismo")
                    }
                },
            )
        }
    }
    RibbonSection("Seleccionar") {
        RibbonRow {
            SelectPill(host, "table.selectCell", "Celda", "Seleccionar celda")
            SelectPill(host, "table.selectRow", "Fila", "Seleccionar fila")
            SelectPill(host, "table.selectColumn", "Columna", "Seleccionar columna")
            SelectPill(host, "table.selectTable", "Tabla", "Seleccionar tabla")
        }
    }
    RibbonSection("Celdas") {
        RibbonRow {
            RibbonPill(
                "Fila de encabezado",
                onClick = { host.run("table.headerRow") },
                selected = host.state("table.headerRow").toggle == ToggleState.ON,
                enabled = host.state("table.headerRow").enabled,
            )
            RibbonPill(
                "Color de celda",
                onClick = { host.ui.ribbon.show(RibbonPage.CELL_SHADING) },
                icon = AmarantoIcons.Palette,
                enabled = host.state("table.shading").enabled,
            )
        }
        RibbonRow {
            AlignPill(host, "Arriba", VerticalAlign.TOP)
            AlignPill(host, "Al centro", VerticalAlign.CENTER)
            AlignPill(host, "Abajo", VerticalAlign.BOTTOM)
        }
    }
    TableLookSection(host)
    TableBordersSection(host)
    RibbonSection("Posición y orden") {
        RibbonRow {
            TablePositionPill(host, "Izquierda", TableAlignment.START)
            TablePositionPill(host, "Centrada", TableAlignment.CENTER)
            TablePositionPill(host, "Derecha", TableAlignment.END)
        }
        RibbonRow {
            SelectPill(host, "table.moveUp", "Subir", "Subir la tabla un bloque")
            SelectPill(host, "table.moveDown", "Bajar", "Bajar la tabla un bloque")
            SelectPill(host, "table.split", "Dividir tabla", "Dividir la tabla en la fila del cursor")
        }
        RibbonRow {
            SelectPill(host, "table.sortAscending", "Ordenar A-Z", "Ordenar por la columna del cursor")
            SelectPill(host, "table.sortDescending", "Ordenar Z-A", "Ordenar por la columna del cursor, al revés")
        }
    }
}

@Composable
private fun ImageToolsSection(host: EditorHost) {
    RibbonSection("Imagen seleccionada") {
        RibbonRow {
            for (percent in ImageScales) {
                RibbonPill(
                    "$percent %",
                    onClick = { host.run("image.scale", CommandArgs.Number(percent)) },
                    description = "Cambiar el tamaño al $percent % del actual",
                )
            }
            RibbonPill(
                "Ancho de la hoja",
                onClick = { host.run("image.fitWidth") },
                description = "Ajustar la imagen al ancho disponible",
            )
        }
        RibbonRow {
            RibbonPill(
                "Izquierda",
                onClick = { host.run("image.align", CommandArgs.ImageAlign(Alignment.START)) },
                icon = AmarantoIcons.AlignStart,
                description = "Alinear la imagen a la izquierda",
            )
            RibbonPill(
                "Al centro",
                onClick = { host.run("image.align", CommandArgs.ImageAlign(Alignment.CENTER)) },
                icon = AmarantoIcons.AlignCenter,
                description = "Centrar la imagen",
            )
            RibbonPill(
                "Derecha",
                onClick = { host.run("image.align", CommandArgs.ImageAlign(Alignment.END)) },
                icon = AmarantoIcons.AlignEnd,
                description = "Alinear la imagen a la derecha",
            )
        }
        RibbonRow {
            RibbonPill(
                "Girar a la izquierda",
                onClick = { host.run("image.rotate", CommandArgs.Number(270)) },
                description = "Girar la imagen un cuarto de vuelta a la izquierda",
            )
            RibbonPill(
                "Girar a la derecha",
                onClick = { host.run("image.rotate", CommandArgs.Number(90)) },
                description = "Girar la imagen un cuarto de vuelta a la derecha",
            )
            RibbonPill(
                "Eliminar",
                onClick = { host.run("edit.deleteBackward") },
                icon = AmarantoIcons.Trash,
                description = "Eliminar la imagen",
            )
        }
    }
}

/** Porcentajes del tamaño actual que se ofrecen. */
private val ImageScales = listOf(25, 50, 75, 125)

@Composable
private fun AlignPill(host: EditorHost, label: String, align: VerticalAlign) {
    RibbonPill(
        label,
        onClick = { host.run("table.verticalAlign", CommandArgs.CellAlign(align)) },
        enabled = host.state("table.verticalAlign").enabled,
        description = "Alinear el contenido de la celda: $label",
    )
}

@Composable
private fun TablePositionPill(host: EditorHost, label: String, alignment: TableAlignment) {
    RibbonPill(
        label,
        onClick = { host.run("table.alignment", CommandArgs.TableAlign(alignment)) },
        enabled = host.state("table.alignment").enabled,
        description = "Colocar la tabla: $label",
    )
}

@Composable
private fun TableLookSection(host: EditorHost) {
    RibbonSection("Estilos de tabla") {
        RibbonRow {
            StylePill(host, "Cuadrícula", TableStyle.GRID)
            StylePill(host, "Encabezado", TableStyle.HEADER_COLOR)
            StylePill(host, "Filas alternas", TableStyle.BANDED)
        }
        RibbonRow {
            StylePill(host, "Solo líneas", TableStyle.HORIZONTAL_LINES)
            StylePill(host, "Sin bordes", TableStyle.NO_BORDERS)
        }
    }
}

@Composable
private fun StylePill(host: EditorHost, label: String, style: TableStyle) {
    RibbonPill(
        label,
        onClick = { host.run("table.style", CommandArgs.StyleChoice(style)) },
        enabled = host.state("table.style").enabled,
        description = "Estilo de tabla: $label",
    )
}

@Composable
private fun TableBordersSection(host: EditorHost) {
    val ribbon = host.ui.ribbon
    RibbonSection("Bordes de la selección") {
        RibbonRow {
            BorderPill(host, "Todos", BorderPreset.ALL)
            BorderPill(host, "Ninguno", BorderPreset.NONE)
            BorderPill(host, "Exteriores", BorderPreset.OUTER)
            BorderPill(host, "Interiores", BorderPreset.INNER)
        }
        RibbonRow {
            BorderPill(host, "Arriba", BorderPreset.TOP)
            BorderPill(host, "Abajo", BorderPreset.BOTTOM)
            BorderPill(host, "Izquierdo", BorderPreset.START)
            BorderPill(host, "Derecho", BorderPreset.END)
        }
        RibbonRow {
            RibbonPill("Simple", { ribbon.borderStyle = BorderStyle.SINGLE }, selected = ribbon.borderStyle == BorderStyle.SINGLE)
            RibbonPill("Doble", { ribbon.borderStyle = BorderStyle.DOUBLE }, selected = ribbon.borderStyle == BorderStyle.DOUBLE)
            RibbonPill("Guiones", { ribbon.borderStyle = BorderStyle.DASHED }, selected = ribbon.borderStyle == BorderStyle.DASHED)
        }
        RibbonRow {
            for ((label, eighths) in BorderWidths) {
                RibbonPill(label, { ribbon.borderEighths = eighths }, selected = ribbon.borderEighths == eighths)
            }
            RibbonPill(
                "Color",
                onClick = { ribbon.show(RibbonPage.BORDER_COLOR) },
                icon = AmarantoIcons.Palette,
            )
        }
    }
}

/** Grosores que se ofrecen, en octavos de punto: ½, 1, 2 y 3 pt. */
private val BorderWidths = listOf("½ pt" to 4, "1 pt" to 8, "2 pt" to 16, "3 pt" to 24)

@Composable
private fun BorderPill(host: EditorHost, label: String, preset: BorderPreset) {
    val ribbon = host.ui.ribbon
    RibbonPill(
        label,
        onClick = {
            val border = Border(ribbon.borderStyle, ribbon.borderEighths, ribbon.borderColor)
            host.run("table.borderPreset", CommandArgs.BorderChoice(preset, border))
        },
        enabled = host.state("table.borderPreset").enabled,
        description = "Bordes: $label",
    )
}

@Composable
private fun TableButton(host: EditorHost, command: String, icon: ImageVector, description: String) {
    CommandButton(host.session, host.revision, command, icon, description, toggles = false)
}

@Composable
private fun SelectPill(host: EditorHost, command: String, label: String, description: String) {
    RibbonPill(
        label,
        onClick = { host.run(command) },
        enabled = host.state(command).enabled,
        description = description,
    )
}

@Composable
private fun LinkSection(host: EditorHost) {
    val context = LocalContext.current
    val destination = host.observe("enlace") { state.linkUnderCaret }
    val remove = host.state("insert.removeLink")
    RibbonSection("Enlace") {
        RibbonRow {
            RibbonPill(
                "Insertar enlace",
                onClick = { host.ui.dialog = EditorDialog.LINK },
                description = "Convierte el texto seleccionado en un enlace a una página web, correo o teléfono",
            )
            RibbonPill(
                "Abrir enlace",
                onClick = {
                    destination?.let { url ->
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        try {
                            context.startActivity(intent)
                        } catch (_: ActivityNotFoundException) {
                            // No hay ninguna app que abra esta dirección.
                        }
                    }
                },
                enabled = destination != null,
                description = destination ?: "Pon el cursor sobre un enlace",
            )
            RibbonPill("Quitar enlace", onClick = { host.run("insert.removeLink") }, enabled = remove.enabled)
        }
    }
}

/** Formato del cuadro de texto: solo aparece con el cursor dentro de uno. */
@Composable
private fun TextBoxFormatSection(host: EditorHost) {
    if (!host.state("box.preset").enabled) return
    val width = host.observe { state.pageSetup.contentWidth }
    val current = host.observe<Int?> {
        (state.document.block(state.selection.anchor.blockIndex) as? com.amaranto.core.model.block.Table)?.columnWidths?.firstOrNull()
    } ?: width
    RibbonSection("Formato del cuadro de texto") {
        RibbonRow {
            listOf(
                "frame" to "Marco",
                "plain" to "Sin borde",
                "note" to "Nota",
                "quote" to "Cita",
                "highlight" to "Destacado",
            ).forEach { (id, label) ->
                RibbonPill(label, onClick = { host.run("box.preset", CommandArgs.Text(id)) }, description = "Estilo del cuadro: $label")
            }
        }
        RibbonRow {
            listOf(
                "NONE" to "Sin línea",
                "SINGLE" to "Línea simple",
                "DOUBLE" to "Línea doble",
                "DASHED" to "Línea discontinua",
            ).forEach { (id, label) ->
                RibbonPill(label, onClick = { host.run("box.borderStyle", CommandArgs.Text(id)) }, description = "Tipo de borde: $label")
            }
            RibbonPill(
                "Color de fondo",
                onClick = { host.ui.ribbon.show(RibbonPage.CELL_SHADING) },
                icon = AmarantoIcons.Palette,
            )
        }
        RibbonRow {
            val step = maxOf(360, width / 10)
            RibbonPill("Más ancho", onClick = { host.run("box.width", CommandArgs.Number(current + step)) })
            RibbonPill("Más estrecho", onClick = { host.run("box.width", CommandArgs.Number(current - step)) })
            listOf(
                com.amaranto.core.model.block.TableAlignment.START to "A la izquierda",
                com.amaranto.core.model.block.TableAlignment.CENTER to "Centrado",
                com.amaranto.core.model.block.TableAlignment.END to "A la derecha",
            ).forEach { (value, label) ->
                RibbonPill(label, onClick = { host.run("table.alignment", CommandArgs.TableAlign(value)) })
            }
        }
    }
}

/** Formas básicas: se elige el color y se toca la forma para ponerla en el cursor. */
@Composable
private fun ShapesSection(host: EditorHost) {
    val colors = listOf(
        "Guinda" to 0xFF8E2A4A.toInt(),
        "Azul" to 0xFF2F5FA8.toInt(),
        "Verde" to 0xFF2E7D4F.toInt(),
        "Naranja" to 0xFFD9822B.toInt(),
        "Gris" to 0xFF5A5A6E.toInt(),
        "Negro" to 0xFF1C1C24.toInt(),
    )
    val chosen = androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val enabled = host.state("insert.image").enabled
    RibbonSection("Formas") {
        RibbonRow {
            com.amaranto.feature.editor.media.ShapeKind.entries.forEach { kind ->
                RibbonPill(
                    kind.label,
                    onClick = { host.ui.insertShape(kind, colors[chosen.intValue].second) },
                    enabled = enabled,
                    description = "Insertar ${kind.label.lowercase()} en el cursor",
                )
            }
        }
        RibbonRow {
            colors.forEachIndexed { index, (name, _) ->
                RibbonPill(name, onClick = { chosen.intValue = index }, selected = chosen.intValue == index, description = "Color de la forma: $name")
            }
        }
    }
}
