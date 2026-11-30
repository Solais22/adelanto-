package com.amaranto.core.layout

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

/** Páginas apiladas en un mismo plano, en unidades de maquetación. */
class PageStack(pages: List<PageLayout>, val gap: Float = DefaultGap) {
    val width: Float = pages.maxOfOrNull { it.width } ?: 0f
    private val tops = FloatArray(pages.size)
    private val lefts = FloatArray(pages.size)
    private val bottoms = FloatArray(pages.size)
    val height: Float

    init {
        var y = 0f
        pages.forEachIndexed { index, page ->
            tops[index] = y
            bottoms[index] = y + page.height
            lefts[index] = (width - page.width) / 2
            y += page.height + gap
        }
        height = maxOf(0f, y - gap)
    }

    val count: Int get() = tops.size

    fun top(page: Int): Float = tops[page]

    fun left(page: Int): Float = lefts[page]

    /** Página que contiene [y]; en el hueco entre dos, la más cercana. */
    fun pageAt(y: Float): Int {
        var low = 0
        var high = count - 1
        while (low < high) {
            val middle = (low + high) / 2
            if (y > bottoms[middle] + gap / 2) low = middle + 1 else high = middle
        }
        return low
    }

    /** Páginas que se ven entre [top] y [bottom], con una de margen a cada lado. */
    fun visiblePages(top: Float, bottom: Float): IntRange {
        if (count == 0) return IntRange.EMPTY
        return maxOf(0, pageAt(top) - 1)..minOf(count - 1, pageAt(bottom) + 1)
    }

    private companion object {
        /** 12 puntos entre hojas. */
        const val DefaultGap = 48f
    }
}

/** Cuentas del zoom y del desplazamiento, sin nada de Android para poder probarlas. */
object ViewportMath {
    const val MinZoom = 0.25f
    const val MaxZoom = 5f

    /** Los porcentajes por los que pasan los botones de acercar y alejar. */
    private val Steps = intArrayOf(25, 33, 50, 67, 75, 90, 100, 110, 125, 150, 175, 200, 250, 300, 400, 500)
    private const val RubberCoefficient = 0.55f
    private const val ZoomRubberRange = 0.35f
    private const val SnapRange = 0.08f

    /** Píxeles por unidad: al 100 % un punto tipográfico ocupa un dp. */
    fun scale(zoom: Float, density: Float): Float = zoom * density / LayoutUnits.PerPoint

    /** Zoom con el que [contentWidth] llena [viewportWidth] píxeles dejando [padding] a cada lado. */
    fun fitZoom(viewportWidth: Float, contentWidth: Float, density: Float, padding: Float): Float {
        if (contentWidth <= 0f || density <= 0f) return 1f
        return ((viewportWidth - 2 * padding) / (contentWidth * scale(1f, density))).coerceIn(0.1f, MaxZoom)
    }

    /** [fit] si [zoom] se queda a un 8 % o menos de él; si no, [zoom] sin cambios. */
    fun snapZoom(zoom: Float, fit: Float): Float =
        if (fit > 0f && abs(zoom / fit - 1f) <= SnapRange) fit else zoom

    /**
     * Porcentaje que se enseña: el entero más cercano al zoom, sin contar el tramo de goma
     * que se pasa de los límites mientras se pellizca.
     */
    fun percent(zoom: Float, min: Float): Int = (zoom.coerceIn(min, MaxZoom) * 100).roundToInt()

    /** El siguiente porcentaje al acercar ([direction] positivo) o al alejar. */
    fun step(percent: Int, direction: Int): Int = if (direction > 0) {
        Steps.firstOrNull { it > percent } ?: Steps.last()
    } else {
        Steps.lastOrNull { it < percent } ?: Steps.first()
    }

    /**
     * Posición de [percent] en un deslizador de 0 a 1. Es logarítmica: así el 100 % queda
     * hacia la mitad y no pegado al principio.
     */
    fun sliderFraction(percent: Int): Float {
        val zoom = (percent / 100f).coerceIn(MinZoom, MaxZoom)
        return ln(zoom / MinZoom) / ln(MaxZoom / MinZoom)
    }

    /** El porcentaje que corresponde a una posición del deslizador. */
    fun sliderPercent(fraction: Float): Int =
        (100f * MinZoom * (MaxZoom / MinZoom).pow(fraction.coerceIn(0f, 1f))).roundToInt()

    /** En pantallas muy estrechas el mínimo baja para que siempre se pueda ver la hoja entera. */
    fun minZoom(fit: Float): Float = minOf(MinZoom, fit)

    /** Zoom visible mientras se pellizca más allá de un límite: cada vez cuesta más. */
    fun rubberZoom(zoom: Float, min: Float, max: Float): Float {
        fun band(excess: Float) = ZoomRubberRange * (1f - 1f / (excess * RubberCoefficient / ZoomRubberRange + 1f))
        return when {
            zoom > max -> max * (1f + band(zoom / max - 1f))
            zoom < min -> min / (1f + band(min / zoom - 1f))
            else -> zoom
        }
    }

    /**
     * Valores permitidos del desplazamiento en un eje. [content] y [viewport] en píxeles.
     * Si el contenido cabe, queda fijo: centrado o pegado al principio.
     */
    fun offsetRange(
        content: Float,
        viewport: Float,
        paddingStart: Float,
        paddingEnd: Float,
        center: Boolean,
    ): ClosedFloatingPointRange<Float> {
        if (content + paddingStart + paddingEnd <= viewport) {
            val fixed = if (center) (viewport - content) / 2 else paddingStart
            return fixed..fixed
        }
        return (viewport - content - paddingEnd)..paddingStart
    }

    /** Desplazamiento que deja quieto el punto [focus] al pasar de la escala [from] a [to]. */
    fun zoomOffset(offset: Float, focus: Float, from: Float, to: Float): Float =
        if (abs(from) < 1e-6f) offset else focus - (focus - offset) * (to / from)

    /**
     * Desplazamiento que hace visible el tramo [start, end] de la pantalla (ya con [offset]
     * aplicado) dejando [margin] libre. Si no cabe, manda el principio.
     */
    fun reveal(offset: Float, start: Float, end: Float, viewport: Float, margin: Float): Float = when {
        end - start + 2 * margin > viewport -> offset + (margin - start)
        start < margin -> offset + (margin - start)
        end > viewport - margin -> offset - (end - (viewport - margin))
        else -> offset
    }
}
