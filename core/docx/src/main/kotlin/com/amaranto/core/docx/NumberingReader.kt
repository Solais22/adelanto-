package com.amaranto.core.docx

import com.amaranto.core.model.list.AbstractNumbering
import com.amaranto.core.model.list.ListLevel
import com.amaranto.core.model.list.NumberFormat
import com.amaranto.core.model.list.Numbering
import com.amaranto.core.model.list.NumberingInstance

/** Lee las listas (`numbering.xml`). */
internal object NumberingReader {

    fun read(root: XmlNode?, styles: XmlNode?): Numbering {
        if (root == null) return Numbering()
        val abstractNodes = LinkedHashMap<Int, XmlNode>()
        for (node in root.all("w:abstractNum")) {
            node["w:abstractNumId"]?.toIntOrNull()?.let { abstractNodes[it] = node }
        }
        val numNodes = LinkedHashMap<Int, XmlNode>()
        for (node in root.all("w:num")) {
            val id = node["w:numId"]?.toIntOrNull() ?: continue
            if (id > 0) numNodes[id] = node
        }
        val abstracts = LinkedHashMap<Int, AbstractNumbering>()
        for ((id, node) in abstractNodes) {
            val source = linked(node, abstractNodes, numNodes, styles)
            val declared = source.all("w:lvl").associateBy { it["w:ilvl"]?.toIntOrNull() }
            abstracts[id] = AbstractNumbering(id, List(9) { level(declared[it], it) })
        }

        val instances = LinkedHashMap<Int, NumberingInstance>()
        var nextAbstract = (abstracts.keys.maxOrNull() ?: 0) + 1
        for ((numId, node) in numNodes) {
            val abstractId = node.value("w:abstractNumId")?.toIntOrNull() ?: continue
            val base = abstracts[abstractId] ?: continue
            val starts = LinkedHashMap<Int, Int>()
            val levels = base.levels.toMutableList()
            var changed = false
            for (override in node.all("w:lvlOverride")) {
                val index = override["w:ilvl"]?.toIntOrNull()?.takeIf { it in 0..8 } ?: continue
                override.value("w:startOverride")?.toIntOrNull()?.let { starts[index] = it }
                override.child("w:lvl")?.let {
                    levels[index] = level(it, index)
                    changed = true
                }
            }
            // Un nivel redefinido para una sola lista necesita su propia definición.
            val used = if (changed) {
                val id = nextAbstract++
                abstracts[id] = AbstractNumbering(id, levels)
                id
            } else {
                abstractId
            }
            instances[numId] = NumberingInstance(numId, used, starts)
        }
        return Numbering(abstracts, instances)
    }

    /** Una definición puede estar vacía y remitir a la de un estilo de lista. */
    private fun linked(
        node: XmlNode,
        abstracts: Map<Int, XmlNode>,
        nums: Map<Int, XmlNode>,
        styles: XmlNode?,
    ): XmlNode {
        val link = node.value("w:numStyleLink") ?: return node
        abstracts.values.firstOrNull { it.value("w:styleLink") == link }?.let { return it }
        val style = styles?.all("w:style")?.firstOrNull { it["w:styleId"] == link }
        val numId = style?.child("w:pPr")?.child("w:numPr")?.value("w:numId")?.toIntOrNull()
        val target = nums[numId]?.value("w:abstractNumId")?.toIntOrNull()
        return abstracts[target] ?: node
    }

    private fun level(node: XmlNode?, index: Int): ListLevel {
        val defaultIndent = 720 * (index + 1)
        if (node == null) {
            return ListLevel(NumberFormat.DECIMAL, "%${index + 1}.", indentStart = defaultIndent)
        }
        val word = node.value("w:numFmt")
        val format = when (word) {
            "none" -> NumberFormat.BULLET
            else -> Ooxml.NumberFormats.entries.firstOrNull { it.value == word }?.key ?: NumberFormat.DECIMAL
        }
        var text = node.value("w:lvlText").orEmpty()
        if (word == "none") text = ""
        if (word == "bullet") text = bullet(text)
        val indent = node.child("w:pPr")?.child("w:ind")
        return ListLevel(
            format = format,
            text = text,
            start = node.value("w:start")?.toIntOrNull() ?: 1,
            indentStart = if (indent == null) defaultIndent
            else Ooxml.twips(indent["w:start"] ?: indent["w:left"]) ?: 0,
            hanging = if (indent == null) 360 else Ooxml.twips(indent["w:hanging"]) ?: 0,
        )
    }

    private fun bullet(text: String): String {
        if (text == "o") return "◦"
        return text.map { Symbols.of(it) ?: it.toString() }.joinToString("")
    }
}

/** Word dibuja muchas viñetas con las fuentes Symbol y Wingdings; aquí se usan sus equivalentes. */
internal object Symbols {
    private val Known = mapOf(
        0xF0B7 to "•", 0xF0A7 to "▪", 0xF0D8 to "➢", 0xF0FC to "✓", 0xF076 to "❖",
        0xF0A8 to "□", 0xF0E0 to "→",
    )

    /** El equivalente de un carácter de esas fuentes, o null si es un carácter normal. */
    fun of(char: Char): String? {
        if (char.code !in 0xF000..0xF0FF) return null
        return Known[char.code] ?: "•"
    }

    fun isKnown(code: Int): Boolean = code in Known
}
