package com.amaranto.core.model

import com.amaranto.core.model.block.Paragraph
import com.amaranto.core.model.position.DocPosition

/** Un título del documento: su nivel (0 es el más alto), su texto y dónde empieza. */
data class Heading(val level: Int, val text: String, val position: DocPosition)

/** El esquema del documento, para moverse por él. */
object Outline {
    /** Los párrafos del cuerpo con nivel de esquema y texto. Los de las tablas no cuentan. */
    fun of(document: Document): List<Heading> {
        val result = ArrayList<Heading>()
        var index = 0
        for (section in document.sections) {
            for (block in section.blocks) {
                if (block is Paragraph && block.text.isNotBlank()) {
                    val level = document.styles
                        .resolveParagraphProperties(block.properties, block.styleId)
                        .outlineLevel
                    if (level != null) result.add(Heading(level, block.text.trim(), DocPosition(index, 0)))
                }
                index++
            }
        }
        return result
    }
}
