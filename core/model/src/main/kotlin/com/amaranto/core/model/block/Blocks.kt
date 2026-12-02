package com.amaranto.core.model.block

import com.amaranto.core.model.style.Alignment

/** Elemento de nivel de bloque. */
sealed interface Block {
    /** Offsets válidos: 0..positionLength. En bloques sin texto, 0 es antes y 1 después. */
    val positionLength: Int
        get() = if (this is Paragraph) length else 1
}

data class Crop(val left: Float = 0f, val top: Float = 0f, val right: Float = 0f, val bottom: Float = 0f) {
    init {
        require(left >= 0f && top >= 0f && right >= 0f && bottom >= 0f) { "El recorte no puede ser negativo" }
        require(left + right < 1f && top + bottom < 1f) { "El recorte no puede cubrir toda la imagen" }
    }
}

enum class TextWrap { INLINE, SQUARE, TIGHT, TOP_AND_BOTTOM, BEHIND, IN_FRONT }

/**
 * Imagen en bloque. [width] y [height] van en twips, como las medidas de página.
 * Los bytes viven fuera del modelo y se referencian con [mediaId].
 */
data class Image(
    val mediaId: String,
    val width: Int,
    val height: Int,
    val rotationDegrees: Int = 0,
    val crop: Crop = Crop(),
    val wrap: TextWrap = TextWrap.INLINE,
    val altText: String = "",
    /** Dónde queda en el ancho de la página: START (izquierda), CENTER o END (derecha). */
    val align: Alignment = Alignment.START,
) : Block {
    init {
        require(width > 0 && height > 0) { "La imagen necesita un tamaño positivo" }
        require(rotationDegrees in 0..359) { "La rotación va de 0 a 359 grados" }
    }
}

data object PageBreak : Block
