package com.amaranto.core.docx

import com.amaranto.core.model.Document
import com.amaranto.core.model.block.FieldType
import com.amaranto.core.model.block.Image
import com.amaranto.core.model.block.PageBreak
import com.amaranto.core.model.block.Paragraph
import com.amaranto.core.model.block.Run
import com.amaranto.core.model.block.Table
import com.amaranto.core.model.block.TextWrap
import com.amaranto.core.model.list.ListKind
import com.amaranto.core.model.list.Numbering
import com.amaranto.core.model.page.HeaderFooter
import com.amaranto.core.model.page.Section
import com.amaranto.core.model.review.Comment
import com.amaranto.core.model.review.CommentReply
import com.amaranto.core.model.review.Revision
import com.amaranto.core.model.review.RunAnnotations
import com.amaranto.core.model.style.NumberingRef
import com.amaranto.core.model.style.ParagraphProperties

/** Un documento con un poco de todo. */
object SampleDocument {
    fun rich(): Document {
        val (numbering, list) = Numbering().addList(ListKind.DECIMAL)
        val revision = Revision(1, "Ana", 1_700_000_000_000)
        val annotated = RunAnnotations(insertion = revision, commentIds = setOf(1))
        val footer = HeaderFooter(listOf(Paragraph(listOf(Run("1", field = FieldType.PAGE_NUMBER)))))
        return Document(
            sections = listOf(
                Section(
                    blocks = listOf(
                        Paragraph(listOf(Run("Título")), styleId = "Title"),
                        Paragraph(listOf(Run("uno", annotations = annotated)), properties = ParagraphProperties(numbering = NumberingRef(list))),
                        Table.create(3, 3, 9000),
                        Image("foto.png", 2000, 1000, rotationDegrees = 45, wrap = TextWrap.TIGHT),
                        PageBreak,
                        Paragraph(listOf(Run("fin"))),
                    ),
                    footer = footer,
                ),
                Section(listOf(Table.create(1, 2, 9000))),
            ),
            numbering = numbering,
            comments = mapOf(1 to Comment(1, "Ana", 0, "Nota", listOf(CommentReply("Luis", 0, "Sí")))),
        )
    }
}
