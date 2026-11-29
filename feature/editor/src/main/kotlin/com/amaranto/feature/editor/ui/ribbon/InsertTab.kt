package com.amaranto.feature.editor.ui.ribbon

import androidx.compose.runtime.Composable
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.core.engine.command.CommandArgs
import com.amaranto.core.engine.command.ToggleState
import com.amaranto.feature.editor.ui.EditorDialog
import com.amaranto.feature.editor.ui.EditorHost

private val TableRows = 1..20

/** Más columnas no caben con comodidad en una hoja vista en el teléfono. */
private val TableColumns = 1..8

@Composable
internal fun InsertTab(host: EditorHost) {
    TableSection(host)
    // Las herramientas de tabla solo aparecen con el cursor dentro de una.
    if (host.state("table.delete").enabled) TableToolsSection(host)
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
    RibbonSection("Tabla") {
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
