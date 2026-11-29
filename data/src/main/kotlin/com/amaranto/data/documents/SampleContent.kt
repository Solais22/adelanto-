package com.amaranto.data.documents

import com.amaranto.core.model.Document
import com.amaranto.core.model.block.Block
import com.amaranto.core.model.block.PageBreak
import com.amaranto.core.model.block.Paragraph
import com.amaranto.core.model.block.Run
import com.amaranto.core.model.block.Table
import com.amaranto.core.model.block.TableCell
import com.amaranto.core.model.block.TableRow
import com.amaranto.core.model.list.ListKind
import com.amaranto.core.model.list.Numbering
import com.amaranto.core.model.page.PageSetup
import com.amaranto.core.model.page.Section
import com.amaranto.core.model.style.Alignment
import com.amaranto.core.model.style.CharFormat
import com.amaranto.core.model.style.NumberingRef
import com.amaranto.core.model.style.ParagraphProperties
import com.amaranto.data.model.DocumentSummary

private val SampleIds: Set<String> = setOf(
    "informe-final", "curriculum", "ensayo-clase", "carta-formal",
    "planeacion-semanal", "notas-lectura", "presupuesto",
)

private val Sentences = listOf(
    "Este texto es de ejemplo y sirve para probar cómo se escribe, se selecciona y se desplaza la hoja.",
    "Puedes tocar cualquier palabra para colocar el cursor y seguir escribiendo desde ahí.",
    "Un doble toque selecciona la palabra completa y un tercer toque selecciona todo el párrafo.",
    "Las asas redondas permiten ajustar con precisión el principio y el final de la selección.",
    "Al pellizcar la pantalla la hoja se acerca o se aleja y rebota con suavidad en los límites.",
    "Los párrafos largos se reparten entre páginas sin que tengas que preocuparte por ello.",
    "La barra sobre el teclado aplica negrita, cursiva, subrayado y listas al instante.",
    "Cada cambio se puede deshacer y rehacer tantas veces como haga falta.",
    "Las tablas, las listas y los saltos de página forman parte del mismo documento.",
    "Cambia lo que quieras: es un buen lugar para experimentar sin miedo a perder nada importante.",
)

/** Párrafo de ejemplo que varía con [seed] sin usar azar. */
private fun sentences(seed: Int, count: Int): String =
    (0 until count).joinToString(" ") { Sentences[(seed + it * 3) % Sentences.size] }

private fun text(value: String, format: CharFormat = CharFormat()) = Run(value, format)

private fun paragraph(vararg runs: Run, style: String = "Normal", properties: ParagraphProperties = ParagraphProperties()) =
    Paragraph(runs.toList(), styleId = style, properties = properties)

private fun heading(value: String) = paragraph(text(value), style = "Heading1")

private fun listItem(value: String, numId: Int) =
    paragraph(text(value), properties = ParagraphProperties(numbering = NumberingRef(numId)))

private fun sampleTable(page: Int): Table {
    fun cell(value: String, header: Boolean = false) = TableCell(
        blocks = listOf(paragraph(text(value, CharFormat(bold = header)))),
        shading = if (header) 0xFFE4E7F7.toInt() else null,
    )
    val width = PageSetup().contentWidth / 3
    return Table(
        columnWidths = listOf(width, width, width),
        rows = listOf(
            TableRow(listOf(cell("Actividad", true), cell("Responsable", true), cell("Avance", true)), isHeader = true),
            TableRow(listOf(cell("Revisión $page"), cell("Equipo A"), cell("80 %"))),
            TableRow(listOf(cell("Entrega $page"), cell("Equipo B"), cell("45 %"))),
        ),
    )
}

private fun firstPage(title: String, numId: Int): List<Block> = listOf(
    paragraph(text(title), style = "Title"),
    paragraph(text("Documento de ejemplo de Amaranto"), style = "Subtitle"),
    paragraph(text(sentences(0, 3))),
    heading("Cómo probar el editor"),
    paragraph(
        text("Escribe con el teclado, usa "),
        text("negrita", CharFormat(bold = true)),
        text(", "),
        text("cursiva", CharFormat(italic = true)),
        text(" o "),
        text("subrayado", CharFormat(underline = true)),
        text(" y mantén presionado el texto para abrir el menú."),
    ),
    listItem("Toca para colocar el cursor.", numId),
    listItem("Toca dos veces para elegir una palabra.", numId),
    listItem("Pellizca para acercar o alejar la hoja.", numId),
)

private fun otherPage(page: Int, numId: Int): List<Block> = buildList {
    add(heading("Sección $page"))
    add(paragraph(text(sentences(page, 3))))
    add(
        paragraph(
            text(sentences(page + 1, 4)),
            properties = ParagraphProperties(alignment = Alignment.JUSTIFY),
        ),
    )
    if (page % 3 == 0) {
        add(listItem(sentences(page + 2, 1), numId))
        add(listItem(sentences(page + 3, 1), numId))
    }
    add(paragraph(text(sentences(page + 4, 3))))
    if (page % 5 == 2) add(sampleTable(page))
    add(paragraph(text(sentences(page + 5, 2))))
}

/**
 * Contenido inicial de un documento. Los de ejemplo traen texto repartido en tantas páginas
 * como indica su ficha (una sección por página); los demás empiezan en blanco.
 */
fun sampleContent(summary: DocumentSummary): Document {
    if (summary.id !in SampleIds) return Document()
    val (numbering, numId) = Numbering().addList(ListKind.BULLET)
    val blocks = ArrayList<Block>()
    blocks.addAll(firstPage(summary.title, numId))
    for (page in 2..summary.pageCount) {
        blocks.add(PageBreak)
        blocks.addAll(otherPage(page, numId))
    }
    return Document(sections = listOf(Section(blocks)), numbering = numbering)
}
