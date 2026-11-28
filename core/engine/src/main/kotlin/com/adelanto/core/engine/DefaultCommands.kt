package com.adelanto.core.engine

import com.adelanto.core.engine.clipboard.clipboardCommands
import com.adelanto.core.engine.command.Command
import com.adelanto.core.engine.format.formatCommands
import com.adelanto.core.engine.insert.imageCommands
import com.adelanto.core.engine.layout.layoutCommands
import com.adelanto.core.engine.paragraph.listCommands
import com.adelanto.core.engine.paragraph.paragraphCommands
import com.adelanto.core.engine.review.reviewCommands
import com.adelanto.core.engine.search.searchCommands
import com.adelanto.core.engine.selection.selectionCommands
import com.adelanto.core.engine.style.styleCommands
import com.adelanto.core.engine.table.tableCommands
import com.adelanto.core.engine.text.textCommands

/** Comandos incluidos. Deshacer y rehacer los añade [Editor]. */
object DefaultCommands {
    fun all(): List<Command> =
        selectionCommands() + textCommands() + clipboardCommands() + searchCommands() +
            formatCommands() + paragraphCommands() + listCommands() + styleCommands() +
            tableCommands() + imageCommands() + layoutCommands() + reviewCommands()
}
