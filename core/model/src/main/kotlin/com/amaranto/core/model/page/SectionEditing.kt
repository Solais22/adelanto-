package com.amaranto.core.model.page

import com.amaranto.core.model.Document

/**
 * Parte la sección que contiene el bloque [blockIndex] para que ese bloque abra una sección
 * nueva, que empieza en página nueva y hereda la hoja, el encabezado y el pie. Devuelve null si
 * el bloque ya abre una sección.
 */
fun Document.splitSectionAt(blockIndex: Int): Document? {
    require(blockIndex in 0 until blockCount) { "No existe el bloque $blockIndex" }
    val index = sectionIndexOf(blockIndex)
    var start = 0
    for (i in 0 until index) start += sections[i].blocks.size
    val local = blockIndex - start
    if (local == 0) return null
    val section = sections[index]
    val result = sections.toMutableList()
    result[index] = section.copy(blocks = section.blocks.subList(0, local))
    result.add(index + 1, section.copy(blocks = section.blocks.subList(local, section.blocks.size)))
    return copy(sections = result)
}

/**
 * Quita el salto que abre la sección [sectionIndex]: sus bloques pasan a la sección anterior,
 * que conserva su hoja, su encabezado y su pie. Devuelve null si es la primera sección.
 */
fun Document.mergeSectionWithPrevious(sectionIndex: Int): Document? {
    if (sectionIndex !in 1 until sections.size) return null
    val previous = sections[sectionIndex - 1]
    val current = sections[sectionIndex]
    val result = sections.toMutableList()
    result[sectionIndex - 1] = previous.copy(blocks = previous.blocks + current.blocks)
    result.removeAt(sectionIndex)
    return copy(sections = result)
}
