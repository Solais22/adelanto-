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
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.core.designsystem.motion.pressClickable
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.core.engine.command.CommandArgs
import com.amaranto.core.engine.command.ToggleState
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
    TableSection(host)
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

@Composable
private fun TableToolsSection(host: EditorHost) {
    RibbonSection("En la tabla") {
        RibbonRow {
            ActionPill(host, "table.insertRowBelow", "Fila debajo")
            ActionPill(host, "table.insertColumnRight", "Columna a la derecha")
            ActionPill(host, "table.deleteRow", "Eliminar fila")
            ActionPill(host, "table.deleteColumn", "Eliminar columna")
            ActionPill(host, "table.delete", "Eliminar tabla")
        }
        RibbonRow {
            ActionPill(host, "table.mergeCells", "Combinar celdas")
            ActionPill(host, "table.splitCell", "Dividir celda")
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
    }
}
