package com.amaranto.core.model.style

enum class StyleType { PARAGRAPH, CHARACTER }

data class Style(
    val id: String,
    val name: String,
    val type: StyleType = StyleType.PARAGRAPH,
    val basedOn: String? = null,
    val nextStyleId: String? = null,
    val charFormat: CharFormat = CharFormat(),
    val paragraphProperties: ParagraphProperties = ParagraphProperties(),
)

/** Conjunto de estilos con herencia (`basedOn`) y valores por defecto del documento. */
data class StyleSheet(
    val styles: Map<String, Style>,
    val defaultCharFormat: CharFormat = DEFAULT_CHAR,
    val defaultParagraphProperties: ParagraphProperties = DEFAULT_PARAGRAPH,
) {
    operator fun get(id: String): Style? = styles[id]

    /** Cadena del estilo hacia sus ancestros. Corta los ciclos. */
    fun chain(id: String?): List<Style> {
        val result = ArrayList<Style>()
        val seen = HashSet<String>()
        var current = id
        while (current != null && seen.add(current)) {
            val style = styles[current] ?: break
            result.add(style)
            current = style.basedOn
        }
        return result
    }

    /** Cascada: valor directo, estilo de carácter, estilo de párrafo y valores por defecto. */
    fun resolveCharFormat(direct: CharFormat, characterStyleId: String?, paragraphStyleId: String?): CharFormat {
        var result = direct
        chain(characterStyleId).forEach { result = result.over(it.charFormat) }
        chain(paragraphStyleId).forEach { result = result.over(it.charFormat) }
        return result.over(defaultCharFormat)
    }

    fun resolveParagraphProperties(direct: ParagraphProperties, styleId: String?): ParagraphProperties {
        var result = direct
        chain(styleId).forEach { result = result.over(it.paragraphProperties) }
        return result.over(defaultParagraphProperties)
    }

    /** Indica si guardar [style] crearía un ciclo de herencia. */
    fun createsCycle(style: Style): Boolean {
        val seen = hashSetOf(style.id)
        var current = style.basedOn
        while (current != null) {
            if (!seen.add(current)) return true
            current = styles[current]?.basedOn
        }
        return false
    }

    fun put(style: Style): StyleSheet = copy(styles = styles + (style.id to style))

    companion object {
        const val NORMAL = "Normal"

        val DEFAULT_CHAR = CharFormat(
            bold = false,
            italic = false,
            underline = false,
            strikethrough = false,
            verticalPosition = VerticalPosition.BASELINE,
            fontFamily = "Carlito",
            fontSizeHalfPoints = 22,
        )

        val DEFAULT_PARAGRAPH = ParagraphProperties(
            alignment = Alignment.START,
            indentStart = 0,
            indentEnd = 0,
            firstLineIndent = 0,
            lineSpacing = 240,
            spaceBefore = 0,
            spaceAfter = 0,
        )

        /** Estilos integrados: Normal, Título, Subtítulo y Título 1 a 3. */
        fun builtIn(): StyleSheet {
            fun heading(level: Int, halfPoints: Int) = Style(
                id = "Heading$level",
                name = "Título $level",
                basedOn = NORMAL,
                nextStyleId = NORMAL,
                charFormat = CharFormat(bold = true, fontSizeHalfPoints = halfPoints, color = 0xFF2F4F9E.toInt()),
                paragraphProperties = ParagraphProperties(spaceBefore = 240, spaceAfter = 80, outlineLevel = level - 1),
            )
            val list = listOf(
                Style(NORMAL, "Normal", paragraphProperties = ParagraphProperties(spaceAfter = 160, lineSpacing = 259)),
                Style(
                    id = "Title", name = "Título", basedOn = NORMAL, nextStyleId = NORMAL,
                    charFormat = CharFormat(fontSizeHalfPoints = 56),
                    paragraphProperties = ParagraphProperties(spaceAfter = 80, lineSpacing = 240),
                ),
                Style(
                    id = "Subtitle", name = "Subtítulo", basedOn = NORMAL, nextStyleId = NORMAL,
                    charFormat = CharFormat(fontSizeHalfPoints = 28, color = 0xFF5A5A6E.toInt()),
                ),
                heading(1, 32),
                heading(2, 26),
                heading(3, 24),
            )
            return StyleSheet(list.associateBy { it.id })
        }
    }
}
