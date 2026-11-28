package com.adelanto.core.engine.command

import com.adelanto.core.model.block.Block
import com.adelanto.core.model.block.CellBorders
import com.adelanto.core.model.block.Crop
import com.adelanto.core.model.block.Image
import com.adelanto.core.model.block.TextWrap
import com.adelanto.core.model.page.PageSetup
import com.adelanto.core.model.position.Selection
import com.adelanto.core.model.search.SearchOptions
import com.adelanto.core.model.style.Style

/** Argumentos de un comando. Son datos puros para poder grabarlos como macros. */
sealed interface CommandArgs {
    data object None : CommandArgs
    data class Text(val value: String) : CommandArgs
    data class Number(val value: Int) : CommandArgs
    data class Color(val argb: Int?) : CommandArgs
    data class Select(val selection: Selection) : CommandArgs
    data class Fragment(val blocks: List<Block>) : CommandArgs
    data class Find(
        val query: String,
        val replacement: String = "",
        val options: SearchOptions = SearchOptions(),
    ) : CommandArgs
    data class TableSize(val rows: Int, val columns: Int) : CommandArgs
    data class Picture(val image: Image) : CommandArgs
    data class Size(val width: Int, val height: Int) : CommandArgs
    data class Cropping(val crop: Crop) : CommandArgs
    data class Wrapping(val wrap: TextWrap) : CommandArgs
    data class Borders(val borders: CellBorders) : CommandArgs
    data class Page(val setup: PageSetup) : CommandArgs
    data class StyleDefinition(val style: Style) : CommandArgs
    data class Revisions(val ids: Set<Int>) : CommandArgs
}

/** Obtiene los argumentos con el tipo esperado o falla con un mensaje claro. */
inline fun <reified T : CommandArgs> CommandArgs.expect(): T =
    requireNotNull(this as? T) { "Se esperaban argumentos ${T::class.simpleName} y llegaron $this" }
