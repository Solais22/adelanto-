package com.adelanto.core.engine

import com.adelanto.core.engine.command.CommandArgs
import com.adelanto.core.engine.history.History
import com.adelanto.core.model.Document
import com.adelanto.core.model.block.Block
import com.adelanto.core.model.block.Paragraph
import com.adelanto.core.model.block.Run
import com.adelanto.core.model.page.Section
import com.adelanto.core.model.position.CellAddress
import com.adelanto.core.model.position.DocPosition
import com.adelanto.core.model.position.Selection

class FakeClock(var now: Long = 0) {
    fun advance(millis: Long) {
        now += millis
    }
}

fun paragraph(text: String) = Paragraph(if (text.isEmpty()) emptyList() else listOf(Run(text)))

fun editorOf(vararg blocks: Block, clock: FakeClock = FakeClock()) = Editor(
    Document(listOf(Section(blocks.toList().ifEmpty { listOf(Paragraph()) }))),
    history = History(clock = { clock.now }),
)

fun editor(vararg lines: String, clock: FakeClock = FakeClock()) =
    editorOf(*lines.map { paragraph(it) }.toTypedArray(), clock = clock)

fun at(block: Int, offset: Int) = DocPosition(block, offset)

fun inCell(table: Int, row: Int, cell: Int, offset: Int = 0) = DocPosition(table, offset, CellAddress(row, cell, 0))

fun Editor.select(anchor: DocPosition, focus: DocPosition = anchor) {
    execute("select.set", CommandArgs.Select(Selection(anchor, focus)))
}

fun Editor.select(block: Int, from: Int, to: Int = from) = select(at(block, from), at(block, to))

/** Escribe carácter a carácter, como un teclado. */
fun Editor.typeText(text: String) {
    text.codePoints().forEach {
        execute("edit.insertText", CommandArgs.Text(String(Character.toChars(it))))
    }
}

fun Editor.run(id: String, value: String) = execute(id, CommandArgs.Text(value))

fun Editor.run(id: String, value: Int) = execute(id, CommandArgs.Number(value))

val Editor.document: Document get() = state.document

val Editor.texts: List<String>
    get() = document.blocks.map { (it as? Paragraph)?.text ?: it::class.simpleName!! }

fun Editor.paragraph(index: Int) = document.block(index) as Paragraph

val Editor.cursor: DocPosition get() = state.selection.focus
