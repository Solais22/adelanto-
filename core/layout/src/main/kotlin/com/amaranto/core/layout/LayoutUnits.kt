package com.amaranto.core.layout

/**
 * Unidad de maquetación: un cuarto de punto. No depende del zoom ni de la pantalla, así que
 * acercar la hoja nunca cambia dónde se corta una línea.
 */
object LayoutUnits {
    const val PerPoint = 4
    private const val TwipsPerUnit = 20 / PerPoint

    fun fromTwips(twips: Int): Float = twips.toFloat() / TwipsPerUnit

    fun fromHalfPoints(halfPoints: Int): Float = halfPoints * PerPoint / 2f
}
