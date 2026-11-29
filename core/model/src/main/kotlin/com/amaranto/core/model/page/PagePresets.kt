package com.amaranto.core.model.page

import kotlin.math.roundToInt

/** Un centímetro en twips (1440 twips por pulgada, 2,54 cm por pulgada). */
private const val TwipsPerCm = 1440.0 / 2.54

/** Medidas de página escritas en centímetros, con coma o punto decimal. */
object Measures {
    fun twipsFromCm(cm: Double): Int = (cm * TwipsPerCm).roundToInt()

    /** Los twips como centímetros con dos decimales como mucho: "2,54", "21". */
    fun cmText(twips: Int): String {
        val hundredths = (twips / TwipsPerCm * 100).roundToInt()
        val whole = hundredths / 100
        val rest = hundredths % 100
        return when {
            rest == 0 -> "$whole"
            rest % 10 == 0 -> "$whole,${rest / 10}"
            else -> "$whole,${rest.toString().padStart(2, '0')}"
        }
    }

    /** Twips de un texto en centímetros; null si no es un número entre 0 y [MaxCm]. */
    fun parseCm(text: String): Int? {
        val cm = text.trim().replace(',', '.').toDoubleOrNull() ?: return null
        return if (cm >= 0.0 && cm <= MaxCm) twipsFromCm(cm) else null
    }

    /** El lado más largo que admite Word: 22 pulgadas. */
    const val MaxCm = 55.88
}

/** Tamaños de papel que se ofrecen, siempre en vertical. */
enum class PaperPreset(val label: String, val size: PageSize) {
    LETTER("Carta", PageSize.LETTER),
    LEGAL("Oficio", PageSize.LEGAL),
    A3("A3", PageSize.A3),
    A4("A4", PageSize.A4),
    A5("A5", PageSize.A5),
    JIS_B4("JIS B4", PageSize.JIS_B4),
    ;

    /** "21,59 × 27,94 cm" */
    val dimensions: String get() = "${Measures.cmText(size.width)} × ${Measures.cmText(size.height)} cm"

    companion object {
        fun of(size: PageSize): PaperPreset? = entries.firstOrNull { it.size == size }
    }
}

/** Márgenes prefijados, los mismos que ofrece Word. */
enum class MarginPreset(val label: String, val margins: Margins) {
    NORMAL("Normales", Margins(1440, 1440, 1440, 1440)),
    NARROW("Estrechos", Margins(720, 720, 720, 720)),
    MODERATE("Moderados", Margins(1440, 1440, 1080, 1080)),
    WIDE("Anchos", Margins(1440, 1440, 2880, 2880)),
    ;

    companion object {
        fun of(margins: Margins): MarginPreset? = entries.firstOrNull { it.margins == margins }
    }
}
