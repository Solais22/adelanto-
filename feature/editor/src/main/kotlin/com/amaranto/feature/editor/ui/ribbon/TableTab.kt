package com.amaranto.feature.editor.ui.ribbon

import androidx.compose.runtime.Composable
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.feature.editor.ui.EditorHost

/**
 * Pestaña «Tabla»: aparece sola con el cursor dentro de una tabla y reúne todo lo que se
 * puede cambiar de ella. Primero el color, que se elige por celda, fila, columna o toda la
 * tabla; después estilo, bordes, filas y columnas, tamaño, posición y orden.
 */
@Composable
internal fun TableTab(host: EditorHost) {
    ColorSection(host)
    TableToolsSection(host)
}

/** Cada botón selecciona lo que dice (celda, fila, columna o tabla) y abre la paleta de color. */
@Composable
private fun ColorSection(host: EditorHost) {
    RibbonSection("Color · elige qué pintar") {
        RibbonRow {
            ShadePill(host, "Celda", "table.selectCell", "Pintar la celda del cursor")
            ShadePill(host, "Fila", "table.selectRow", "Pintar toda la fila del cursor")
            ShadePill(host, "Columna", "table.selectColumn", "Pintar toda la columna del cursor")
            ShadePill(host, "Tabla", "table.selectTable", "Pintar toda la tabla")
        }
    }
}

@Composable
private fun ShadePill(host: EditorHost, label: String, select: String, description: String) {
    RibbonPill(
        label,
        icon = AmarantoIcons.Palette,
        enabled = host.state(select).enabled,
        onClick = {
            host.run(select)
            host.ui.ribbon.show(RibbonPage.CELL_SHADING)
        },
        description = "$description; en la paleta puedes crear un color propio",
    )
}
