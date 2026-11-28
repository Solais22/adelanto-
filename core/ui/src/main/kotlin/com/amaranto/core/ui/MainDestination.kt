package com.amaranto.core.ui

import androidx.compose.ui.graphics.vector.ImageVector
import com.amaranto.core.designsystem.components.GlassNavItem
import com.amaranto.core.designsystem.icons.AmarantoIcons

/** Las cuatro pantallas de la barra inferior, en orden. */
enum class MainDestination(val label: String, val icon: ImageVector) {
    Home("Inicio", AmarantoIcons.Home),
    Library("Biblioteca", AmarantoIcons.Grid),
    Templates("Plantillas", AmarantoIcons.Document),
    Settings("Ajustes", AmarantoIcons.Settings),
}

/** Elementos de la barra inferior (también se usan en la vista previa de Apariencia). */
val MainNavItems: List<GlassNavItem>
    get() = MainDestination.entries.map { GlassNavItem(it.label, it.icon) }
