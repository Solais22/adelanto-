package com.amaranto.core.docx

import com.amaranto.core.model.review.Comment
import com.amaranto.core.model.review.CommentReply

/** Lee los comentarios y, si el archivo los tiene, sus respuestas y cuáles están resueltos. */
internal object CommentsReader {

    /** Respuestas encadenadas que se siguen como mucho. */
    private const val MaxChain = 100

    private class Entry(val comment: Comment, val paragraphIds: List<String>)

    private class Extra(val parent: String?, val done: Boolean)

    fun read(comments: XmlNode?, extended: XmlNode?): Map<Int, Comment> {
        if (comments == null) return emptyMap()
        val entries = LinkedHashMap<Int, Entry>()
        for (node in comments.all("w:comment")) {
            val id = node["w:id"]?.toIntOrNull() ?: continue
            val paragraphs = Nodes.blocks(node).filter { it.name == "w:p" }
            entries[id] = Entry(
                Comment(
                    id = id,
                    author = node["w:author"].orEmpty(),
                    dateMillis = Ooxml.millis(node["w:date"]),
                    text = paragraphs.joinToString("\n", transform = ::plainText),
                ),
                paragraphs.mapNotNull { it["w14:paraId"] },
            )
        }
        val extras = extended?.all("w15:commentEx").orEmpty().mapNotNull { node ->
            val id = node["w15:paraId"] ?: return@mapNotNull null
            id to Extra(node["w15:paraIdParent"], node["w15:done"] in listOf("1", "true"))
        }.toMap()
        val byParagraph = HashMap<String, Int>()
        entries.forEach { (id, entry) -> entry.paragraphIds.forEach { byParagraph[it] = id } }

        fun extra(id: Int): Extra? = entries[id]?.paragraphIds?.firstNotNullOfOrNull { extras[it] }

        /** El comentario del que cuelga [id], siguiendo la cadena sin caer en ciclos. */
        fun root(id: Int): Int {
            var current = id
            val seen = hashSetOf(id)
            while (true) {
                val parent = extra(current)?.parent?.let { byParagraph[it] } ?: return current
                if (!seen.add(parent) || seen.size > MaxChain) return id
                current = parent
            }
        }

        val replies = LinkedHashMap<Int, MutableList<CommentReply>>()
        val roots = ArrayList<Int>()
        for ((id, entry) in entries) {
            val top = root(id)
            if (top == id) {
                roots.add(id)
            } else {
                val comment = entry.comment
                replies.getOrPut(top) { ArrayList() }
                    .add(CommentReply(comment.author, comment.dateMillis, comment.text))
            }
        }
        return roots.associateWith { id ->
            entries.getValue(id).comment.copy(replies = replies[id].orEmpty(), resolved = extra(id)?.done == true)
        }
    }

    private fun plainText(paragraph: XmlNode): String {
        val text = StringBuilder()
        fun collect(node: XmlNode) {
            when (node.name) {
                "w:t" -> text.append(node.text)
                "w:tab" -> text.append('\t')
                "w:br", "w:cr" -> text.append('\n')
                // Las tabulaciones de las propiedades no son texto.
                "w:pPr", "w:rPr", "w:del" -> Unit
                else -> node.children.forEach(::collect)
            }
        }
        paragraph.children.forEach(::collect)
        return text.toString()
    }
}
