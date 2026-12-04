package com.amaranto.core.docx

import com.amaranto.core.model.style.CharFormat
import com.amaranto.core.model.style.NumberingRef
import com.amaranto.core.model.style.ParagraphProperties
import com.amaranto.core.model.style.TabAlign
import com.amaranto.core.model.style.TabLeader
import com.amaranto.core.model.style.TabStop
import com.amaranto.core.model.style.VerticalPosition

/** Fuentes del tema del documento: "Cuerpo" y "Encabezados" en Word. */
internal data class ThemeFonts(val major: String? = null, val minor: String? = null) {
    companion object {
        fun read(theme: XmlNode?): ThemeFonts {
            val scheme = theme?.find("a:fontScheme") ?: return ThemeFonts()
            fun latin(name: String) = scheme.child(name)?.child("a:latin")?.get("typeface")?.takeIf { it.isNotBlank() }
            return ThemeFonts(latin("a:majorFont"), latin("a:minorFont"))
        }
    }
}

/** Lee las propiedades de carácter (`w:rPr`) y de párrafo (`w:pPr`). */
internal class PropertyReader(private val theme: ThemeFonts, private val losses: LossReport) {

    fun charFormat(properties: XmlNode?): CharFormat {
        if (properties == null) return CharFormat()
        if (Unsupported.any { Ooxml.toggle(properties.child(it)) == true }) losses.add(Loss.FORMATTING)
        val strike = Ooxml.toggle(properties.child("w:strike"))
        val doubleStrike = Ooxml.toggle(properties.child("w:dstrike"))
        val highlight = Ooxml.Highlights[properties.value("w:highlight")]
            ?: Ooxml.color(properties.child("w:shd")?.get("w:fill"))
        return CharFormat(
            bold = Ooxml.toggle(properties.child("w:b")),
            italic = Ooxml.toggle(properties.child("w:i")),
            underline = properties.value("w:u")?.let { it != "none" },
            strikethrough = if (strike == true || doubleStrike == true) true else strike ?: doubleStrike,
            verticalPosition = when (properties.value("w:vertAlign")) {
                "superscript" -> VerticalPosition.SUPERSCRIPT
                "subscript" -> VerticalPosition.SUBSCRIPT
                "baseline" -> VerticalPosition.BASELINE
                else -> null
            },
            fontFamily = properties.child("w:rFonts")?.let(::fontFamily),
            fontSizeHalfPoints = properties.value("w:sz")?.toIntOrNull()?.takeIf { it in 1..3276 },
            color = Ooxml.color(properties.value("w:color")),
            highlight = highlight,
        )
    }

    private fun fontFamily(fonts: XmlNode): String? {
        // Una referencia al tema tiene prioridad sobre el nombre escrito, como en Word.
        val reference = fonts["w:asciiTheme"] ?: fonts["w:hAnsiTheme"]
        val fromTheme = when {
            reference == null -> null
            reference.startsWith("major") -> theme.major
            else -> theme.minor
        }
        return fromTheme ?: (fonts["w:ascii"] ?: fonts["w:hAnsi"])?.takeIf { it.isNotBlank() }
    }

    fun paragraphProperties(properties: XmlNode?): ParagraphProperties {
        if (properties == null) return ParagraphProperties()
        if (properties.child("w:pBdr") != null ||
            Ooxml.color(properties.child("w:shd")?.get("w:fill")) != null
        ) {
            losses.add(Loss.FORMATTING)
        }
        val indent = properties.child("w:ind")
        val hanging = Ooxml.twips(indent?.get("w:hanging"))
        val spacing = properties.child("w:spacing")
        val rule = spacing?.get("w:lineRule")
        val line = Ooxml.twips(spacing?.get("w:line"))
        val proportional = rule == null || rule == "auto"
        if (line != null && !proportional) losses.add(Loss.FORMATTING)
        return ParagraphProperties(
            alignment = Ooxml.alignment(properties.value("w:jc")),
            indentStart = within(Ooxml.twips(indent?.get("w:start") ?: indent?.get("w:left"))),
            indentEnd = within(Ooxml.twips(indent?.get("w:end") ?: indent?.get("w:right"))),
            firstLineIndent = within(
                if (hanging != null) -hanging.coerceAtLeast(-MaxTwips) else Ooxml.twips(indent?.get("w:firstLine")),
            ),
            lineSpacing = line?.takeIf { proportional && it > 0 }?.coerceAtMost(MaxTwips),
            spaceBefore = Ooxml.twips(spacing?.get("w:before"))?.coerceIn(0, MaxTwips),
            spaceAfter = Ooxml.twips(spacing?.get("w:after"))?.coerceIn(0, MaxTwips),
            numbering = numbering(properties.child("w:numPr")),
            outlineLevel = properties.value("w:outlineLvl")?.toIntOrNull()?.takeIf { it in 0..8 },
            tabStops = tabStops(properties.child("w:tabs")),
        )
    }

    /** Tabuladores izquierdo, centrado y derecho; los decimales y de barra se leen como izquierdos. */
    private fun tabStops(tabs: XmlNode?): List<TabStop> {
        val stops = tabs?.children.orEmpty().filter { it.name == "w:tab" }.mapNotNull { tab ->
            val position = Ooxml.twips(tab["w:pos"])?.takeIf { it in 1..TabStop.MaxPosition } ?: return@mapNotNull null
            val kind = tab["w:val"]
            if (kind == "clear" || kind == "bar") return@mapNotNull null
            val align = when (kind) {
                "center" -> TabAlign.CENTER
                "right", "end" -> TabAlign.RIGHT
                else -> TabAlign.LEFT
            }
            val leader = when (tab["w:leader"]) {
                "dot", "middleDot" -> TabLeader.DOTS
                "underscore", "hyphen", "heavy" -> TabLeader.LINE
                else -> TabLeader.NONE
            }
            TabStop(position, align, leader)
        }
        return stops.sortedBy { it.position }.distinctBy { it.position }.take(TabStop.MaxStops)
    }

    private fun within(twips: Int?): Int? = twips?.coerceIn(-MaxTwips, MaxTwips)

    private fun numbering(properties: XmlNode?): NumberingRef? {
        val numId = properties?.value("w:numId")?.toIntOrNull()?.takeIf { it >= 0 } ?: return null
        val level = properties.value("w:ilvl")?.toIntOrNull() ?: 0
        return NumberingRef(numId, level.coerceIn(0, 8))
    }

    private companion object {
        /** 22 pulgadas, la medida más grande que admite Word. */
        const val MaxTwips = 31_680

        val Unsupported = listOf("w:caps", "w:smallCaps", "w:vanish")
    }
}
