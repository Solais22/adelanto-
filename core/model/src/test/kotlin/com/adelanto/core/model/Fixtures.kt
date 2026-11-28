package com.adelanto.core.model

import com.adelanto.core.model.block.Block
import com.adelanto.core.model.block.Paragraph
import com.adelanto.core.model.block.Run
import com.adelanto.core.model.page.Section
import com.adelanto.core.model.position.DocPosition
import com.adelanto.core.model.position.DocRange
import com.adelanto.core.model.style.CharFormat

val BOLD = CharFormat(bold = true)
val ITALIC = CharFormat(italic = true)

fun paragraph(text: String, format: CharFormat = CharFormat()) =
    Paragraph(if (text.isEmpty()) emptyList() else listOf(Run(text, format)))

fun document(vararg texts: String) = Document(listOf(Section(texts.map { paragraph(it) })))

fun documentOf(vararg blocks: Block) = Document(listOf(Section(blocks.toList())))

fun at(block: Int, offset: Int) = DocPosition(block, offset)

fun range(fromBlock: Int, from: Int, toBlock: Int, to: Int) = DocRange(at(fromBlock, from), at(toBlock, to))

val Document.texts: List<String> get() = blocks.map { (it as? Paragraph)?.text ?: it::class.simpleName!! }
