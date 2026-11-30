package com.amaranto.core.docx

import com.amaranto.core.model.style.ParagraphProperties
import com.amaranto.core.model.style.Style
import com.amaranto.core.model.style.StyleSheet
import com.amaranto.core.model.style.StyleType

/** Un estilo de tabla: solo interesan sus bordes y el formato de párrafo que impone. */
internal data class TableStyle(
    val basedOn: String?,
    val borders: Map<String, XmlNode>,
    val paragraph: ParagraphProperties,
)

internal class StylesResult(
    val sheet: StyleSheet,
    /** Identificadores del archivo a identificadores del modelo. */
    val paragraphIds: Map<String, String>,
    val characterIds: Map<String, String>,
    private val tableStyles: Map<String, TableStyle>,
    val defaultTableStyle: String?,
) {
    /** El estilo de tabla [id] y sus antecesores, del más cercano al más lejano. */
    fun tableChain(id: String?): List<TableStyle> {
        val result = ArrayList<TableStyle>()
        val seen = HashSet<String>()
        var current = id ?: defaultTableStyle
        while (current != null && seen.add(current)) {
            val style = tableStyles[current] ?: break
            result.add(style)
            current = style.basedOn
        }
        return result
    }
}

internal object StylesReader {

    fun read(root: XmlNode?, properties: PropertyReader): StylesResult {
        val defaults = root?.child("w:docDefaults")
        val defaultChar = properties
            .charFormat(defaults?.child("w:rPrDefault")?.child("w:rPr"))
            .over(Ooxml.DefaultChar)
        val defaultParagraph = properties
            .paragraphProperties(defaults?.child("w:pPrDefault")?.child("w:pPr"))
            .copy(numbering = null, outlineLevel = null)
            .over(Ooxml.DefaultParagraph)

        val nodes = root?.all("w:style").orEmpty().filter { it["w:styleId"] != null }
        val paragraphNodes = nodes.filter { (it["w:type"] ?: "paragraph") == "paragraph" }
        val characterNodes = nodes.filter { it["w:type"] == "character" }

        val normal = paragraphNodes.firstOrNull { isDefault(it) }
            ?: paragraphNodes.firstOrNull { it["w:styleId"] == StyleSheet.NORMAL }

        // Los estilos que Amaranto conoce reciben su identificador propio, aunque el archivo
        // esté en otro idioma: Word los reconoce por el nombre en inglés.
        val known = LinkedHashMap<XmlNode, Pair<String, String>>()
        if (normal != null) known[normal] = StyleSheet.NORMAL to "Normal"
        for (node in paragraphNodes) {
            if (node === normal) continue
            val identity = knownIdentity(node.value("w:name")) ?: continue
            if (known.values.none { it.first == identity.first }) known[node] = identity
        }

        val taken = HashSet<String>()
        taken.add(StyleSheet.NORMAL)
        known.values.forEach { taken.add(it.first) }
        val paragraphIds = LinkedHashMap<String, String>()
        val characterIds = LinkedHashMap<String, String>()
        val names = HashMap<XmlNode, String>()
        val ids = HashMap<XmlNode, String>()
        for (node in paragraphNodes + characterNodes) {
            val source = node["w:styleId"] ?: continue
            val identity = known[node]
            val id = identity?.first ?: unique(source, taken)
            ids[node] = id
            names[node] = identity?.second ?: node.value("w:name") ?: source
            if (node["w:type"] == "character") characterIds[source] = id else paragraphIds[source] = id
        }

        val styles = LinkedHashMap<String, Style>()
        for (node in paragraphNodes + characterNodes) {
            val id = ids[node] ?: continue
            val character = node["w:type"] == "character"
            val map = if (character) characterIds else paragraphIds
            var paragraph = if (character) ParagraphProperties() else properties.paragraphProperties(node.child("w:pPr"))
            val heading = HeadingId.matchEntire(id)
            if (heading != null && paragraph.outlineLevel == null) {
                paragraph = paragraph.copy(outlineLevel = heading.groupValues[1].toInt() - 1)
            }
            styles[id] = Style(
                id = id,
                name = names.getValue(node),
                type = if (character) StyleType.CHARACTER else StyleType.PARAGRAPH,
                basedOn = node.value("w:basedOn")?.let { map[it] }?.takeIf { it != id },
                nextStyleId = node.value("w:next")?.let { paragraphIds[it] },
                charFormat = properties.charFormat(node.child("w:rPr")),
                paragraphProperties = paragraph,
            )
        }
        // Lo que falte para que el editor pueda ofrecer sus estilos de siempre.
        if (StyleSheet.NORMAL !in styles) styles[StyleSheet.NORMAL] = Style(StyleSheet.NORMAL, "Normal")
        StyleSheet.builtIn().styles.forEach { (id, style) -> if (id !in styles) styles[id] = style }

        val tableNodes = nodes.filter { it["w:type"] == "table" }
        val tables = tableNodes.associate { node ->
            node["w:styleId"].orEmpty() to TableStyle(
                basedOn = node.value("w:basedOn"),
                borders = node.child("w:tblPr")?.child("w:tblBorders")?.children?.associateBy { it.name }.orEmpty(),
                paragraph = properties.paragraphProperties(node.child("w:pPr")),
            )
        }

        return StylesResult(
            sheet = StyleSheet(styles, defaultChar, defaultParagraph),
            paragraphIds = paragraphIds,
            characterIds = characterIds,
            tableStyles = tables,
            defaultTableStyle = tableNodes.firstOrNull { isDefault(it) }?.get("w:styleId"),
        )
    }

    private val HeadingId = Regex("Heading([1-9])")

    private fun isDefault(node: XmlNode) = node["w:default"] in listOf("1", "true", "on")

    private fun knownIdentity(name: String?): Pair<String, String>? {
        val word = name?.lowercase() ?: return null
        if (word == "title") return "Title" to "Título"
        if (word == "subtitle") return "Subtitle" to "Subtítulo"
        val level = Regex("heading ([1-9])").matchEntire(word)?.groupValues?.get(1) ?: return null
        return "Heading$level" to "Título $level"
    }

    private fun unique(id: String, taken: MutableSet<String>): String {
        var candidate = id
        var number = 2
        while (!taken.add(candidate)) candidate = "${id}_${number++}"
        return candidate
    }
}
