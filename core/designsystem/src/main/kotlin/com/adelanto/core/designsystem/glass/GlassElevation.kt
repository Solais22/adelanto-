package com.adelanto.core.designsystem.glass

/**
 * Nivel de una superficie de vidrio.
 * - [Flat]: elementos pequeños dentro de otra superficie; sin sombra.
 * - [Card]: tarjetas sobre el fondo; relleno translúcido y sombra, sin desenfoque
 *   (detrás solo hay un degradado ya difuso, así que desenfocarlo no cambia nada).
 * - [Floating]: barras, mini barra y hojas; desenfocan lo que pasa por debajo.
 */
enum class GlassElevation { Flat, Card, Floating }
