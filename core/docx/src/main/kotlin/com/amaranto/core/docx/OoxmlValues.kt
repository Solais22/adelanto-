package com.amaranto.core.docx

import com.amaranto.core.model.block.BorderStyle
import com.amaranto.core.model.block.TextWrap
import com.amaranto.core.model.list.NumberFormat
import com.amaranto.core.model.style.Alignment
import com.amaranto.core.model.style.CharFormat
import com.amaranto.core.model.style.ParagraphProperties
import com.amaranto.core.model.style.VerticalPosition
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset
import kotlin.math.roundToInt

/** Correspondencias entre el modelo y las palabras de OOXML, usadas al leer y al escribir. */
internal object Ooxml {

    /** Unidades métricas inglesas por twip. */
    const val EmuPerTwip = 635

    /** Giro de una imagen: sesenta milésimas de grado. */
    const val AngleUnit = 60_000

    /** Recorte de una imagen: cienmilésimas. */
    const val CropUnit = 100_000f

    /** Lo que Word supone cuando un archivo no dice nada. */
    val DefaultChar = CharFormat(
        bold = false,
        italic = false,
        underline = false,
        strikethrough = false,
        verticalPosition = VerticalPosition.BASELINE,
        fontFamily = "Times New Roman",
        fontSizeHalfPoints = 20,
    )

    val DefaultParagraph = ParagraphProperties(
        alignment = Alignment.START,
        indentStart = 0,
        indentEnd = 0,
        firstLineIndent = 0,
        lineSpacing = 240,
        spaceBefore = 0,
        spaceAfter = 0,
    )

    /** Colores de resaltado que Word nombra; cualquier otro se escribe como sombreado. */
    val Highlights: Map<String, Int> = mapOf(
        "yellow" to 0xFFFF00, "green" to 0x00FF00, "cyan" to 0x00FFFF, "magenta" to 0xFF00FF,
        "blue" to 0x0000FF, "red" to 0xFF0000, "darkBlue" to 0x000080, "darkCyan" to 0x008080,
        "darkGreen" to 0x008000, "darkMagenta" to 0x800080, "darkRed" to 0x800000,
        "darkYellow" to 0x808000, "darkGray" to 0x808080, "lightGray" to 0xC0C0C0,
        "black" to 0x000000, "white" to 0xFFFFFF,
    ).mapValues { opaque(it.value) }

    val Alignments: Map<Alignment, String> = mapOf(
        Alignment.START to "left",
        Alignment.CENTER to "center",
        Alignment.END to "right",
        Alignment.JUSTIFY to "both",
    )

    fun alignment(word: String?): Alignment? = when (word) {
        "left", "start" -> Alignment.START
        "center" -> Alignment.CENTER
        "right", "end" -> Alignment.END
        "both", "distribute", "lowKashida", "mediumKashida", "highKashida", "thaiDistribute" -> Alignment.JUSTIFY
        else -> null
    }

    val NumberFormats: Map<NumberFormat, String> = mapOf(
        NumberFormat.BULLET to "bullet",
        NumberFormat.DECIMAL to "decimal",
        NumberFormat.LOWER_LETTER to "lowerLetter",
        NumberFormat.UPPER_LETTER to "upperLetter",
        NumberFormat.LOWER_ROMAN to "lowerRoman",
        NumberFormat.UPPER_ROMAN to "upperRoman",
    )

    val BorderStyles: Map<BorderStyle, String> = mapOf(
        BorderStyle.NONE to "nil",
        BorderStyle.SINGLE to "single",
        BorderStyle.DOUBLE to "double",
        BorderStyle.DASHED to "dashed",
    )

    fun borderStyle(word: String?): BorderStyle = when {
        word == null || word == "nil" || word == "none" -> BorderStyle.NONE
        word == "double" || word == "triple" -> BorderStyle.DOUBLE
        word.startsWith("dash") || word.startsWith("dot") -> BorderStyle.DASHED
        else -> BorderStyle.SINGLE
    }

    val Wraps: Map<TextWrap, String> = mapOf(
        TextWrap.SQUARE to "wrapSquare",
        TextWrap.TIGHT to "wrapTight",
        TextWrap.TOP_AND_BOTTOM to "wrapTopAndBottom",
        TextWrap.BEHIND to "wrapNone",
        TextWrap.IN_FRONT to "wrapNone",
    )

    fun opaque(rgb: Int): Int = rgb or 0xFF000000.toInt()

    /** "FF8800" a ARGB; "auto" o algo no válido es null. */
    fun color(word: String?): Int? {
        if (word == null || word.length != 6) return null
        return word.toIntOrNull(16)?.let(::opaque)
    }

    fun hex(color: Int): String = "%06X".format(color and 0xFFFFFF)

    /** Medida en twips. El formato estricto admite además unidades ("36pt"). */
    fun twips(word: String?): Int? {
        if (word == null) return null
        word.toIntOrNull()?.let { return it }
        val units = mapOf("pt" to 20.0, "in" to 1440.0, "cm" to 1440 / 2.54, "mm" to 144 / 2.54, "pc" to 240.0)
        val factor = units.entries.firstOrNull { word.endsWith(it.key) }
        val number = (if (factor == null) word else word.dropLast(2)).toDoubleOrNull() ?: return null
        val result = number * (factor?.value ?: 1.0)
        return if (result.isFinite()) result.roundToInt() else null
    }

    /** Fecha de una revisión o comentario; 0 si falta o no se entiende. */
    fun millis(word: String?): Long {
        if (word == null) return 0
        return try {
            OffsetDateTime.parse(word).toInstant().toEpochMilli()
        } catch (error: DateTimeException) {
            try {
                // Word también escribe la hora local sin zona.
                LocalDateTime.parse(word).toInstant(ZoneOffset.UTC).toEpochMilli()
            } catch (second: DateTimeException) {
                0
            }
        } catch (error: ArithmeticException) {
            0
        }
    }

    fun date(millis: Long): String = Instant.ofEpochMilli(millis).toString()

    /** Un interruptor de Word (`<w:b/>`): presente y sin negarlo significa encendido. */
    fun toggle(node: XmlNode?): Boolean? {
        if (node == null) return null
        return node["w:val"] !in listOf("0", "false", "off", "none")
    }
}
