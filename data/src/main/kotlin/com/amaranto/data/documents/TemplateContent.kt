package com.amaranto.data.documents

import com.amaranto.core.model.Document
import com.amaranto.core.model.block.Block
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
import com.amaranto.data.model.TemplateKind

/**
 * El contenido con el que empieza un documento nuevo de cada plantilla. Los textos entre
 * corchetes son los que la persona sustituye por los suyos.
 */
fun templateContent(template: TemplateKind): Document = when (template) {
    TemplateKind.Blank -> Document()
    TemplateKind.Letter -> letter()
    TemplateKind.Resume -> resume()
    TemplateKind.Report -> report()
    TemplateKind.Essay -> essay()
    TemplateKind.Planning -> planning()
}

private class Builder {
    var numbering = Numbering()
    val blocks = ArrayList<Block>()

    fun add(block: Block) = blocks.add(block)

    fun text(
        value: String,
        style: String = "Normal",
        properties: ParagraphProperties = ParagraphProperties(),
        format: CharFormat = CharFormat(),
    ) = add(Paragraph(listOf(Run(value, format)), style, properties))

    fun blank() = add(Paragraph())

    fun bullets(vararg items: String) {
        val (updated, id) = numbering.addList(ListKind.BULLET)
        numbering = updated
        for (item in items) text(item, properties = ParagraphProperties(numbering = NumberingRef(id)))
    }

    fun numbered(vararg items: String) {
        val (updated, id) = numbering.addList(ListKind.DECIMAL)
        numbering = updated
        for (item in items) text(item, properties = ParagraphProperties(numbering = NumberingRef(id)))
    }

    fun build() = Document(sections = listOf(Section(blocks)), numbering = numbering)
}

private fun tableOf(header: List<String>, rows: List<List<String>>): Table {
    fun cell(value: String, bold: Boolean = false) = TableCell(
        blocks = listOf(Paragraph(listOf(Run(value, CharFormat(bold = bold.takeIf { it }))))),
        shading = if (bold) 0xFFD9E2F3.toInt() else null,
    )
    val width = PageSetup().contentWidth / header.size
    return Table(
        columnWidths = List(header.size) { width },
        rows = listOf(TableRow(header.map { cell(it, bold = true) }, isHeader = true)) +
            rows.map { row -> TableRow(row.map { cell(it) }) },
    )
}

private val Right = ParagraphProperties(alignment = Alignment.END)
private val Justified = ParagraphProperties(alignment = Alignment.JUSTIFY)

private fun letter() = Builder().apply {
    text("[Tu nombre]", properties = Right)
    text("[Tu dirección]", properties = Right)
    text("[Ciudad], [fecha]", properties = Right)
    blank()
    text("[Nombre del destinatario]")
    text("[Cargo y empresa]")
    text("[Dirección del destinatario]")
    blank()
    text("Asunto: [de qué trata la carta]", format = CharFormat(bold = true))
    blank()
    text("Estimado/a [nombre]:")
    text(
        "Me dirijo a usted para [explicar el motivo de la carta en una o dos frases]. " +
            "A continuación detallo lo más importante.",
        properties = Justified,
    )
    text(
        "[Desarrolla aquí tu mensaje: datos, fechas y lo que esperas de la persona que la recibe.]",
        properties = Justified,
    )
    text("Quedo atento/a a su respuesta y le agradezco de antemano su tiempo.", properties = Justified)
    blank()
    text("Atentamente,")
    blank()
    text("[Firma]")
    text("[Tu nombre]")
}.build()

private fun resume() = Builder().apply {
    text("[Tu nombre completo]", style = "Title")
    text("[Puesto al que aspiras]", style = "Subtitle")
    text("[Teléfono]  ·  [Correo]  ·  [Ciudad]")
    text("Perfil", style = "Heading1")
    text("[Dos o tres frases sobre quién eres, qué sabes hacer y qué buscas.]")
    text("Experiencia", style = "Heading1")
    text("[Puesto] — [Empresa]", style = "Heading2")
    text("[Mes y año] a [mes y año]", format = CharFormat(italic = true))
    bullets("[Qué lograste, con un dato concreto]", "[Otra responsabilidad o resultado]")
    text("[Puesto] — [Empresa]", style = "Heading2")
    text("[Mes y año] a [mes y año]", format = CharFormat(italic = true))
    bullets("[Qué lograste, con un dato concreto]", "[Otra responsabilidad o resultado]")
    text("Educación", style = "Heading1")
    text("[Título] — [Institución]", style = "Heading2")
    text("[Año de inicio] a [año de fin]", format = CharFormat(italic = true))
    text("Habilidades", style = "Heading1")
    bullets("[Habilidad]", "[Habilidad]", "[Idioma y nivel]")
}.build()

private fun report() = Builder().apply {
    text("[Título del informe]", style = "Title")
    text("[Autor]  ·  [Fecha]", style = "Subtitle")
    text("Resumen", style = "Heading1")
    text("[En pocas líneas: qué se hizo, qué se encontró y qué se recomienda.]", properties = Justified)
    text("Introducción", style = "Heading1")
    text("[Contexto del tema y objetivo del informe.]", properties = Justified)
    text("Desarrollo", style = "Heading1")
    text("[Primer apartado]", style = "Heading2")
    text("[Explica aquí.]", properties = Justified)
    text("[Segundo apartado]", style = "Heading2")
    text("[Explica aquí.]", properties = Justified)
    text("Resultados", style = "Heading1")
    add(tableOf(listOf("Concepto", "Valor", "Observaciones"), List(3) { listOf("[…]", "[…]", "[…]") }))
    blank()
    text("Conclusiones", style = "Heading1")
    numbered("[Primera conclusión]", "[Segunda conclusión]", "[Recomendación]")
}.build()

private fun essay() = Builder().apply {
    val body = ParagraphProperties(alignment = Alignment.JUSTIFY, lineSpacing = 360, firstLineIndent = 720)
    text("[Título del ensayo]", style = "Title", properties = ParagraphProperties(alignment = Alignment.CENTER))
    text("[Tu nombre]  ·  [Materia]  ·  [Fecha]", properties = ParagraphProperties(alignment = Alignment.CENTER))
    text("Introducción", style = "Heading1")
    text("[Presenta el tema y tu tesis: la idea que vas a defender.]", properties = body)
    text("Desarrollo", style = "Heading1")
    text("[Primer argumento, con un ejemplo o una cita que lo apoye.]", properties = body)
    text("[Segundo argumento, con su ejemplo.]", properties = body)
    text("Conclusión", style = "Heading1")
    text("[Resume lo dicho y cierra con tu postura.]", properties = body)
    text("Referencias", style = "Heading1")
    bullets("[Autor. (Año). Título. Editorial.]")
}.build()

private fun planning() = Builder().apply {
    text("Planeación semanal", style = "Title")
    text("[Grupo]  ·  [Semana del … al …]", style = "Subtitle")
    text("Objetivos de la semana", style = "Heading1")
    bullets("[Objetivo]", "[Objetivo]")
    text("Actividades", style = "Heading1")
    val days = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes")
    add(tableOf(listOf("Día", "Tema", "Actividades", "Materiales"), days.map { listOf(it, "", "", "") }))
    blank()
    text("Notas", style = "Heading1")
    text("[Observaciones, pendientes y ajustes para la próxima semana.]")
}.build()
