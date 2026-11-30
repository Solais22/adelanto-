package com.amaranto.core.docx

/** Recorridos del XML que saltan las envolturas que no cambian el contenido. */
internal object Nodes {

    /** De las versiones alternativas de un mismo contenido se toma la moderna. */
    fun preferred(alternate: XmlNode): XmlNode? =
        alternate.child("mc:Choice") ?: alternate.child("mc:Fallback")

    /** Los hijos de un contenedor de bloques, filas o celdas, sin controles de contenido. */
    fun blocks(container: XmlNode): List<XmlNode> {
        val result = ArrayList<XmlNode>(container.children.size)
        fun add(node: XmlNode) {
            for (child in node.children) {
                when (child.name) {
                    "w:sdt" -> child.child("w:sdtContent")?.let(::add)
                    "w:customXml", "w:smartTag", "w:ins", "w:moveTo", "w:del", "w:moveFrom" -> add(child)
                    "mc:AlternateContent" -> preferred(child)?.let(::add)
                    else -> result.add(child)
                }
            }
        }
        add(container)
        return result
    }

    /** El contenido de un tramo de texto, con las alternativas ya elegidas. */
    fun runContent(run: XmlNode): List<XmlNode> {
        if (run.children.none { it.name == "mc:AlternateContent" }) return run.children
        return run.children.flatMap {
            if (it.name == "mc:AlternateContent") preferred(it)?.children.orEmpty() else listOf(it)
        }
    }

    /**
     * Un párrafo completamente vacío que solo está porque Word exige uno detrás de una tabla:
     * al final del contenedor o entre dos tablas.
     */
    fun isTablePadding(nodes: List<XmlNode>, index: Int): Boolean {
        val node = nodes[index]
        if (node.attributes.isNotEmpty() || node.children.isNotEmpty()) return false
        if (nodes.getOrNull(index - 1)?.name != "w:tbl") return false
        val next = nodes.getOrNull(index + 1)?.name
        return next == null || next == "w:tbl" || next == "w:sectPr"
    }

    /** Un párrafo que solo sirve para llevar el final de una sección. */
    fun isSectionCarrier(paragraph: XmlNode): Boolean {
        val properties = paragraph.children.singleOrNull() ?: return false
        return properties.name == "w:pPr" && properties.children.singleOrNull()?.name == "w:sectPr"
    }
}
