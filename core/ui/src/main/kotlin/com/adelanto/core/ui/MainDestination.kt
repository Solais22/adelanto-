package com.adelanto.core.ui

import androidx.compose.ui.graphics.vector.ImageVector
import com.adelanto.core.designsystem.components.GlassNavItem
import com.adelanto.core.designsystem.icons.AdelantoIcons

/** Las cuatro pantallas de la barra inferior, en orden. */
enum class MainDestination(val label: String, val icon: ImageVector) {
    Home("Inicio", AdelantoIcons.Home),
    Library("Biblioteca", AdelantoIcons.Grid),
    Templates("Plantillas", AdelantoIcons.Document),
    Settings("Ajustes", AdelantoIcons.Settings),
}

/** Elementos de la barra inferior (también se usan en la vista previa de Apariencia). */
val MainNavItems: List<GlassNavItem>
    get() = MainDestination.entries.map { GlassNavItem(it.label, it.icon) }
