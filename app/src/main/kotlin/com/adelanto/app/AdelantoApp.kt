package com.adelanto.app

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.adelanto.app.navigation.AdelantoNavHost
import com.adelanto.app.navigation.Routes
import com.adelanto.app.navigation.destinationOf
import com.adelanto.app.navigation.openDocument
import com.adelanto.app.navigation.openTab
import com.adelanto.app.navigation.route
import com.adelanto.core.designsystem.components.LocalChromeState
import com.adelanto.core.designsystem.components.rememberChromeState
import com.adelanto.core.designsystem.glass.BackdropConsumer
import com.adelanto.core.designsystem.glass.backdropSource
import com.adelanto.core.designsystem.glass.rememberBackdropState
import com.adelanto.core.designsystem.motion.LocalSharedTransitionScope
import com.adelanto.core.designsystem.tokens.GlassTokens
import com.adelanto.core.ui.MainDestination
import com.adelanto.data.model.DocumentSummary

/** Las cuatro pantallas principales muestran además la mini barra. */
private fun isTopRoute(route: String?): Boolean =
    MainDestination.entries.any { it.route == route }

/** Espacio que cada ruta deja libre al final para las barras flotantes. */
private fun bottomPaddingFor(route: String): Dp = when {
    isTopRoute(route) ->
        GlassTokens.Size.NavHeight + GlassTokens.Size.MiniBarHeight + GlassTokens.Space.M
    destinationOf(route) != null -> GlassTokens.Size.NavHeight + GlassTokens.Space.S
    else -> GlassTokens.Space.None
}

/** Contenedor de la app: navegación, transición compartida y barras flotantes. */
@Composable
internal fun AdelantoApp(
    lastDocument: DocumentSummary?,
    onDocumentOpened: (String) -> Unit,
) {
    val navController = rememberNavController()
    val chrome = rememberChromeState()
    val backdrop = rememberBackdropState()
    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val destination = destinationOf(route)

    // Mientras se está en el editor la barra recuerda la pestaña de la que se salió.
    var lastDestination by rememberSaveable { mutableStateOf(MainDestination.Home) }
    LaunchedEffect(destination) { destination?.let { lastDestination = it } }
    LaunchedEffect(route) { chrome.show() }

    CompositionLocalProvider(LocalChromeState provides chrome) {
        SharedTransitionLayout(Modifier.fillMaxSize()) {
            CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                Box(Modifier.fillMaxSize()) {
                    AdelantoNavHost(
                        navController = navController,
                        bottomPadding = ::bottomPaddingFor,
                        onDocumentOpened = onDocumentOpened,
                        modifier = Modifier
                            .fillMaxSize()
                            .backdropSource(backdrop)
                            .nestedScroll(chrome.scrollConnection),
                    )
                    BackdropConsumer(backdrop) {
                        BottomBars(
                            // En Apariencia la barra queda fija: es la vista previa en vivo.
                            visible = destination != null &&
                                (chrome.barsVisible || route == Routes.Appearance),
                            selected = destination ?: lastDestination,
                            miniDocument = lastDocument.takeIf { isTopRoute(route) },
                            onSelect = navController::openTab,
                            onContinue = { id ->
                                onDocumentOpened(id)
                                navController.openDocument(id, MiniBarOrigin)
                            },
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }
            }
        }
    }
}
