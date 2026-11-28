package com.amaranto.app.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.amaranto.core.ui.MainDestination

/**
 * Cambia de pestaña conservando el estado de cada una. Pulsar la pestaña en la que ya
 * se está vuelve a su pantalla principal.
 */
internal fun NavController.openTab(destination: MainDestination) {
    if (destinationOf(currentDestination?.route) == destination) {
        popBackStack(destination.route, inclusive = false)
        return
    }
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

internal fun NavController.openDocument(documentId: String, origin: String) {
    navigate(Routes.editor(documentId, origin)) { launchSingleTop = true }
}
